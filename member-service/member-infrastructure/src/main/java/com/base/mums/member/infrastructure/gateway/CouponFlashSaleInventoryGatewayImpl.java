package com.base.mums.member.infrastructure.gateway;

import com.base.mums.member.domain.coupon.CouponFlashSale;
import com.base.mums.member.domain.coupon.CouponFlashSaleInventoryGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RScript;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class CouponFlashSaleInventoryGatewayImpl implements CouponFlashSaleInventoryGateway {

    private static final String KEY_PREFIX = "coupon:flash:";
    private static final long CACHE_GRACE_SECONDS = TimeUnit.HOURS.toSeconds(24);

    private static final long RESULT_SOLD_OUT = -1;
    private static final long RESULT_DUPLICATE = -2;
    private static final long RESULT_CACHE_MISS = -3;
    private static final long RESULT_UPCOMING = -4;
    private static final long RESULT_ENDED = -5;
    private static final long RESULT_OFFLINE = -6;

    /**
     * Redis 使用自身 TIME 命令判断活动时间，避免依赖客户端时间。
     * 判重、校验和扣库存都在一个 Lua 脚本内完成。
     */
    private static final String CLAIM_SCRIPT = """
            redis.replicate_commands()
            local metaKey = KEYS[1]
            local usersKey = KEYS[2]
            local userId = ARGV[1]

            if redis.call('EXISTS', metaKey) == 0 then
                return -3
            end

            local status = tonumber(redis.call('HGET', metaKey, 'status') or '0')
            if status ~= 1 then
                return -6
            end

            local redisTime = redis.call('TIME')
            local now = tonumber(redisTime[1])
            local startTime = tonumber(redis.call('HGET', metaKey, 'startTime') or '0')
            local endTime = tonumber(redis.call('HGET', metaKey, 'endTime') or '0')

            if now < startTime then
                return -4
            end
            if now >= endTime then
                return -5
            end

            if redis.call('SISMEMBER', usersKey, userId) == 1 then
                return -2
            end

            local stock = tonumber(redis.call('HGET', metaKey, 'stock') or '0')
            if stock <= 0 then
                return -1
            end

            redis.call('HINCRBY', metaKey, 'stock', -1)
            redis.call('SADD', usersKey, userId)
            return stock - 1
            """;

    /**
     * 仅在缓存不存在时初始化，避免多个实例用旧的 MySQL 快照互相覆盖。
     */
    private static final String INITIALIZE_SCRIPT = """
            local metaKey = KEYS[1]
            local usersKey = KEYS[2]

            if redis.call('EXISTS', metaKey) == 1 then
                return 0
            end

            redis.call('DEL', usersKey)
            for index = 7, #ARGV do
                redis.call('SADD', usersKey, ARGV[index])
            end

            redis.call('HSET', metaKey, 'status', ARGV[1])
            redis.call('HSET', metaKey, 'startTime', ARGV[2])
            redis.call('HSET', metaKey, 'endTime', ARGV[3])
            redis.call('HSET', metaKey, 'stock', ARGV[4])
            redis.call('HSET', metaKey, 'totalStock', ARGV[5])
            redis.call('EXPIRE', metaKey, ARGV[6])
            redis.call('EXPIRE', usersKey, ARGV[6])
            return 1
            """;

    /** 数据库事务回滚时，只有本次用户标记存在才回补库存，保证补偿幂等。 */
    private static final String COMPENSATE_SCRIPT = """
            local metaKey = KEYS[1]
            local usersKey = KEYS[2]
            local userId = ARGV[1]

            if redis.call('EXISTS', metaKey) == 0 then
                return 0
            end
            if redis.call('SREM', usersKey, userId) == 0 then
                return 0
            end

            local stock = tonumber(redis.call('HINCRBY', metaKey, 'stock', 1))
            local totalStock = tonumber(redis.call('HGET', metaKey, 'totalStock') or stock)
            if stock > totalStock then
                redis.call('HSET', metaKey, 'stock', totalStock)
            end
            return 1
            """;

    private final RedissonClient redissonClient;

    @Override
    public ClaimResult claim(Long activityId, Long userId) {
        Long result = redissonClient.getScript(StringCodec.INSTANCE)
                .eval(RScript.Mode.READ_WRITE,
                        CLAIM_SCRIPT,
                        RScript.ReturnType.INTEGER,
                        List.of(metaKey(activityId), usersKey(activityId)),
                        String.valueOf(userId));

        long value = result == null ? RESULT_CACHE_MISS : result;
        if (value >= 0) return new ClaimResult(ClaimStatus.SUCCESS, (int) value);
        if (value == RESULT_SOLD_OUT) return new ClaimResult(ClaimStatus.SOLD_OUT, 0);
        if (value == RESULT_DUPLICATE) return new ClaimResult(ClaimStatus.DUPLICATE, -1);
        if (value == RESULT_UPCOMING) return new ClaimResult(ClaimStatus.UPCOMING, -1);
        if (value == RESULT_ENDED) return new ClaimResult(ClaimStatus.ENDED, -1);
        if (value == RESULT_OFFLINE) return new ClaimResult(ClaimStatus.OFFLINE, -1);
        return new ClaimResult(ClaimStatus.CACHE_MISS, -1);
    }

    @Override
    public void synchronize(CouponFlashSale flashSale, Collection<Long> claimedUserIds) {
        Long activityId = flashSale.getId();
        RLock lock = redissonClient.getLock(initLockKey(activityId));
        try {
            if (!lock.tryLock(3, 10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("秒杀库存正在初始化，请稍后重试");
            }

            long ttlSeconds = Math.max(60,
                    Duration.between(LocalDateTime.now(), flashSale.getEndTime()).getSeconds()
                            + CACHE_GRACE_SECONDS);
            ZoneId zoneId = ZoneId.systemDefault();

            List<Object> arguments = new ArrayList<>();
            arguments.add(String.valueOf(flashSale.getStatus()));
            arguments.add(String.valueOf(flashSale.getStartTime().atZone(zoneId).toEpochSecond()));
            arguments.add(String.valueOf(flashSale.getEndTime().atZone(zoneId).toEpochSecond()));
            arguments.add(String.valueOf(flashSale.getRemainingStock()));
            arguments.add(String.valueOf(flashSale.getTotalStock()));
            arguments.add(String.valueOf(ttlSeconds));
            if (claimedUserIds != null) {
                claimedUserIds.stream()
                        .map(String::valueOf)
                        .forEach(arguments::add);
            }

            redissonClient.getScript(StringCodec.INSTANCE)
                    .eval(RScript.Mode.READ_WRITE,
                            INITIALIZE_SCRIPT,
                            RScript.ReturnType.INTEGER,
                            List.of(metaKey(activityId), usersKey(activityId)),
                            arguments.toArray());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("秒杀库存初始化被中断", exception);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    public void compensate(Long activityId, Long userId) {
        Long result = redissonClient.getScript(StringCodec.INSTANCE)
                .eval(RScript.Mode.READ_WRITE,
                        COMPENSATE_SCRIPT,
                        RScript.ReturnType.INTEGER,
                        List.of(metaKey(activityId), usersKey(activityId)),
                        String.valueOf(userId));
        if (result != null && result == 1) {
            log.warn("秒杀数据库事务未提交，Redis 库存已补偿: activityId={}, userId={}", activityId, userId);
        }
    }

    @Override
    public void evict(Long activityId) {
        redissonClient.getScript(StringCodec.INSTANCE)
                .eval(RScript.Mode.READ_WRITE,
                        "return redis.call('DEL', KEYS[1], KEYS[2])",
                        RScript.ReturnType.INTEGER,
                        List.of(metaKey(activityId), usersKey(activityId)));
    }

    @Override
    public int getRemaining(Long activityId) {
        Object result = redissonClient.getScript(StringCodec.INSTANCE)
                .eval(RScript.Mode.READ_ONLY,
                        "return redis.call('HGET', KEYS[1], 'stock')",
                        RScript.ReturnType.VALUE,
                        List.of(metaKey(activityId)));
        return result == null ? -1 : Integer.parseInt(result.toString());
    }

    private String metaKey(Long activityId) {
        return KEY_PREFIX + activityId + ":meta";
    }

    private String usersKey(Long activityId) {
        return KEY_PREFIX + activityId + ":users";
    }

    private String initLockKey(Long activityId) {
        return KEY_PREFIX + activityId + ":init-lock";
    }
}
