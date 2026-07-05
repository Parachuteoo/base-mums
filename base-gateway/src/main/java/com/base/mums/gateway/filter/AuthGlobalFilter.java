package com.base.mums.gateway.filter;

import com.base.mums.common.core.constant.GlobalConstants;
import com.base.mums.common.security.constant.SecurityConstants;
import com.base.mums.common.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    private final JwtTokenProvider jwtTokenProvider;
    private final StringRedisTemplate stringRedisTemplate;

    private static final List<String> WHITELIST = List.of(
            "/api/auth/login",
            "/api/auth/refresh",
            "/api/auth/logout",
            "/api/exhibition/published",
            "/api/timeslot/available",
            "/api/verify/check",
            "/api/verify/occupancy/**"
    );

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        // 白名单直接放行
        if (isWhitelisted(path)) {
            return chain.filter(exchange);
        }

        // 提取Token
        String token = extractToken(exchange.getRequest());
        if (!StringUtils.hasText(token)) {
            return unauthorizedResponse(exchange, "未提供Token");
        }

        // 检查黑名单
        String blacklistKey = SecurityConstants.TOKEN_BLACKLIST_PREFIX + token;
        if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(blacklistKey))) {
            return unauthorizedResponse(exchange, "Token已注销");
        }

        // 验证Token
        if (!jwtTokenProvider.validateToken(token)) {
            return unauthorizedResponse(exchange, "Token无效或已过期");
        }

        // 只允许Access Token
        if (!SecurityConstants.TOKEN_TYPE_ACCESS.equals(jwtTokenProvider.getTokenType(token))) {
            return unauthorizedResponse(exchange, "Token类型错误");
        }

        // 注入用户信息到请求头
        Long userId = jwtTokenProvider.getUserId(token);
        String username = jwtTokenProvider.getUsername(token);
        List<String> roles = jwtTokenProvider.getRoles(token);

        ServerHttpRequest modifiedRequest = exchange.getRequest().mutate()
                .header(GlobalConstants.USER_ID_HEADER, String.valueOf(userId))
                .header(GlobalConstants.USERNAME_HEADER, username)
                .header(GlobalConstants.USER_ROLES_HEADER, String.join(",", roles))
                .build();

        return chain.filter(exchange.mutate().request(modifiedRequest).build());
    }

    @Override
    public int getOrder() {
        return -100;
    }

    private boolean isWhitelisted(String path) {
        return WHITELIST.stream().anyMatch(pattern -> pathMatcher.match(pattern, path));
    }

    private String extractToken(ServerHttpRequest request) {
        String bearerToken = request.getHeaders().getFirst(GlobalConstants.TOKEN_HEADER);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(GlobalConstants.TOKEN_PREFIX)) {
            return bearerToken.substring(GlobalConstants.TOKEN_PREFIX.length());
        }
        return request.getQueryParams().getFirst("token");
    }

    private Mono<Void> unauthorizedResponse(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String body = "{\"code\":401,\"message\":\"" + message + "\",\"timestamp\":" + System.currentTimeMillis() + "}";
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }
}
