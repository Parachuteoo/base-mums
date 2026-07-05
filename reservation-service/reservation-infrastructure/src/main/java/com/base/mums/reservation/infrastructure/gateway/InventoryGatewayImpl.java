package com.base.mums.reservation.infrastructure.gateway;

import com.base.mums.reservation.domain.gateway.InventoryGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RScript;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryGatewayImpl implements InventoryGateway {

    private static final String SLOT_STOCK_PREFIX = "reservation:slot:stock:";
    private static final String SLOT_RESERVED_PREFIX = "reservation:slot:reserved:";
    private static final long STOCK_TTL_HOURS = 48;

    private final RedissonClient redissonClient;

    /**
     * Lua 脚本：原子预扣库存
     * KEYS[1] = 库存 key
     * KEYS[2] = 已预约 key
     * ARGV[1] = 请求数量
     * ARGV[2] = TTL（秒）
     * 返回: 1=成功, 0=库存不足, -1=key不存在
     */
    private static final String DEDUCT_SCRIPT = """
            local stockKey = KEYS[1]
            local reservedKey = KEYS[2]
            local quantity = tonumber(ARGV[1])
            local ttl = tonumber(ARGV[2])

            local stock = redis.call('GET', stockKey)
            if stock == false then
                return -1
            end

            local remaining = tonumber(stock)
            if remaining < quantity then
                return 0
            end

            redis.call('DECRBY', stockKey, quantity)
            redis.call('INCRBY', reservedKey, quantity)
            redis.call('EXPIRE', stockKey, ttl)
            redis.call('EXPIRE', reservedKey, ttl)
            return 1
            """;

    /**
     * Lua 脚本：原子回补库存
     * KEYS[1] = 库存 key
     * KEYS[2] = 已预约 key
     * ARGV[1] = 回补数量
     * 返回: 新的库存数
     */
    private static final String REFUND_SCRIPT = """
            local stockKey = KEYS[1]
            local reservedKey = KEYS[2]
            local quantity = tonumber(ARGV[1])

            redis.call('INCRBY', stockKey, quantity)
            redis.call('DECRBY', reservedKey, quantity)

            return redis.call('GET', stockKey)
            """;

    @Override
    public boolean deduct(Long slotId, int quantity) {
        String stockKey = SLOT_STOCK_PREFIX + slotId;
        String reservedKey = SLOT_RESERVED_PREFIX + slotId;
        long ttl = TimeUnit.HOURS.toSeconds(STOCK_TTL_HOURS);

        Long result = redissonClient.getScript(StringCodec.INSTANCE)
                .eval(RScript.Mode.READ_WRITE,
                        DEDUCT_SCRIPT,
                        RScript.ReturnType.INTEGER,
                        List.of(stockKey, reservedKey),
                        String.valueOf(quantity), String.valueOf(ttl));

        if (result == null || result == 0) {
            log.warn("库存预扣失败: slotId={}, quantity={}, result={}", slotId, quantity, result);
            return false;
        }
        if (result == -1) {
            log.warn("库存未初始化: slotId={}", slotId);
            return false;
        }
        log.info("库存预扣成功: slotId={}, quantity={}", slotId, quantity);
        return true;
    }

    @Override
    public void refund(Long slotId, int quantity) {
        String stockKey = SLOT_STOCK_PREFIX + slotId;
        String reservedKey = SLOT_RESERVED_PREFIX + slotId;

        redissonClient.getScript(StringCodec.INSTANCE)
                .eval(RScript.Mode.READ_WRITE,
                        REFUND_SCRIPT,
                        RScript.ReturnType.VALUE,
                        List.of(stockKey, reservedKey),
                        String.valueOf(quantity));

        log.info("库存回补: slotId={}, quantity={}", slotId, quantity);
    }

    @Override
    public int getRemaining(Long slotId) {
        String stockKey = SLOT_STOCK_PREFIX + slotId;
        Object raw = redissonClient.getBucket(stockKey, StringCodec.INSTANCE).get();
        if (raw == null) {
            return -1;
        }
        return Integer.parseInt(raw.toString());
    }

    @Override
    public void initSlot(Long slotId, int totalCapacity) {
        String stockKey = SLOT_STOCK_PREFIX + slotId;
        String reservedKey = SLOT_RESERVED_PREFIX + slotId;
        long ttl = TimeUnit.HOURS.toSeconds(STOCK_TTL_HOURS);

        redissonClient.getBucket(stockKey, StringCodec.INSTANCE).set(String.valueOf(totalCapacity), ttl, TimeUnit.SECONDS);
        redissonClient.getBucket(reservedKey, StringCodec.INSTANCE).set("0", ttl, TimeUnit.SECONDS);
        log.info("初始化时段库存: slotId={}, capacity={}", slotId, totalCapacity);
    }

    @Override
    public int getReserved(Long slotId) {
        String reservedKey = SLOT_RESERVED_PREFIX + slotId;
        Object raw = redissonClient.getBucket(reservedKey, StringCodec.INSTANCE).get();
        if (raw == null) {
            return 0;
        }
        return Integer.parseInt(raw.toString());
    }

    @Override
    public boolean isNearCapacity(Long slotId) {
        int remaining = getRemaining(slotId);
        if (remaining <= 0) {
            return false;
        }
        int reserved = getReserved(slotId);
        int total = remaining + reserved;
        return total > 0 && (double) reserved / total >= 0.8;
    }
}
