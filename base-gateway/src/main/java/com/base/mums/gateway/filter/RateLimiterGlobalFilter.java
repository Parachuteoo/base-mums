package com.base.mums.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

/**
 * 基于 Redis 令牌桶的简易限流过滤器
 * Phase 1: 全局默认速率限制，后续可通过 Nacos 动态配置
 */
@Slf4j
@Component
public class RateLimiterGlobalFilter implements GlobalFilter, Ordered {

    private final ReactiveRedisTemplate<String, String> reactiveRedisTemplate;

    private static final String RATE_LIMIT_PREFIX = "ratelimit:";
    private static final int DEFAULT_REPLENISH_RATE = 10;
    private static final int DEFAULT_BURST_CAPACITY = 20;

    // Lua 脚本：令牌桶算法
    private static final String LUA_SCRIPT = """
            local key = KEYS[1]
            local rate = tonumber(ARGV[1])
            local capacity = tonumber(ARGV[2])
            local now = tonumber(ARGV[3])
            local requested = tonumber(ARGV[4])

            local bucket = redis.call('HMGET', key, 'tokens', 'last_refill')
            local tokens = tonumber(bucket[1]) or capacity
            local lastRefill = tonumber(bucket[2]) or now

            local elapsed = math.max(0, now - lastRefill)
            local refill = elapsed * rate / 1000
            tokens = math.min(capacity, tokens + refill)
            lastRefill = now

            if tokens >= requested then
                tokens = tokens - requested
                redis.call('HMSET', key, 'tokens', tokens, 'last_refill', lastRefill)
                redis.call('EXPIRE', key, 60)
                return 1
            else
                return 0
            end
            """;

    public RateLimiterGlobalFilter(ReactiveRedisTemplate<String, String> reactiveRedisTemplate) {
        this.reactiveRedisTemplate = reactiveRedisTemplate;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String ip = exchange.getRequest().getRemoteAddress() != null
                ? exchange.getRequest().getRemoteAddress().getHostString()
                : "unknown";
        String path = exchange.getRequest().getURI().getPath();
        String key = RATE_LIMIT_PREFIX + path + ":" + ip;

        RedisScript<Long> script = RedisScript.of(LUA_SCRIPT, Long.class);
        List<String> keys = List.of(key);
        List<Object> args = List.of(
                String.valueOf(DEFAULT_REPLENISH_RATE),
                String.valueOf(DEFAULT_BURST_CAPACITY),
                String.valueOf(System.currentTimeMillis()),
                "1"
        );

        return reactiveRedisTemplate.execute(script, keys, args)
                .next()
                .flatMap(allowed -> {
                    if (allowed != null && allowed == 1L) {
                        return chain.filter(exchange);
                    }
                    exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
                    return exchange.getResponse().setComplete();
                })
                .onErrorResume(e -> {
                    log.warn("Rate limiter Redis error: {}", e.getMessage());
                    return chain.filter(exchange);
                })
                .switchIfEmpty(chain.filter(exchange));
    }

    @Override
    public int getOrder() {
        return -50;
    }
}
