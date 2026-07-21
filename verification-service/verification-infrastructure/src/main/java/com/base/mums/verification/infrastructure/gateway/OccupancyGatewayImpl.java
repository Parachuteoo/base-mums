package com.base.mums.verification.infrastructure.gateway;

import com.base.mums.verification.domain.gateway.OccupancyGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class OccupancyGatewayImpl implements OccupancyGateway {

    private static final String OCCUPANCY_PREFIX = "verification:occupancy:";
    private static final long TTL_HOURS = 24;

    private final RedissonClient redissonClient;

    private String key(Long exhibitionId, String venue) {
        return OCCUPANCY_PREFIX + exhibitionId + ":" + venue;
    }

    @Override
    public int increment(Long exhibitionId, String venue, int maxCapacity) {
        String k = key(exhibitionId, venue);
        var counter = redissonClient.getAtomicLong(k);
        while (true) {
            long current = counter.get();
            if (current >= maxCapacity) return -1;
            if (counter.compareAndSet(current, current + 1)) {
                counter.expire(TTL_HOURS, TimeUnit.HOURS);
                return (int) (current + 1);
            }
        }
    }

    @Override
    public int decrement(Long exhibitionId, String venue) {
        String k = key(exhibitionId, venue);
        long current = redissonClient.getAtomicLong(k).get();
        if (current > 0) {
            long count = redissonClient.getAtomicLong(k).decrementAndGet();
            return (int) count;
        }
        return 0;
    }

    @Override
    public int getCurrent(Long exhibitionId, String venue) {
        String k = key(exhibitionId, venue);
        var counter = redissonClient.getAtomicLong(k);
        if (!counter.isExists()) return -1;
        long count = counter.get();
        return (int) count;
    }

    @Override
    public void init(Long exhibitionId, String venue, int initialCount) {
        String k = key(exhibitionId, venue);
        redissonClient.getAtomicLong(k).compareAndSet(0, initialCount);
        redissonClient.getBucket(k, StringCodec.INSTANCE).expire(TTL_HOURS, TimeUnit.HOURS);
        log.info("Occupancy initialized: exhibition={}, venue={}, count={}", exhibitionId, venue, initialCount);
    }
}
