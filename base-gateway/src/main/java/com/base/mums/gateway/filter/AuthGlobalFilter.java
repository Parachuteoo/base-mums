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
import org.springframework.http.HttpMethod;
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
            "/api/auth/login", "/api/auth/wechat/login", "/api/auth/refresh", "/api/auth/logout",
            "/api/exhibition/published", "/api/timeslot/available",
            "/api/coupon/flash-sales/active"
    );

    /** Public catalogue data used before a visitor signs in; write operations remain protected. */
    private static final List<String> PUBLIC_GET_PATHS = List.of(
            "/api/exhibition/*", "/api/ticket-price/exhibition/*",
            "/api/guide", "/api/guide/*", "/api/guide-schedule/guide/*",
            "/api/guide-review/guide/*", "/api/member/card-plans", "/api/coupon/templates"
    );

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        if (isWhitelisted(path, exchange.getRequest().getMethod())) {
            return chain.filter(exchange);
        }

        String token = extractToken(exchange.getRequest());
        if (!StringUtils.hasText(token)) {
            return unauthorizedResponse(exchange, "未提供登录凭证");
        }
        String blacklistKey = SecurityConstants.TOKEN_BLACKLIST_PREFIX + token;
        if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(blacklistKey))) {
            return unauthorizedResponse(exchange, "登录凭证已注销");
        }
        if (!jwtTokenProvider.validateToken(token)) {
            return unauthorizedResponse(exchange, "登录凭证无效或已过期");
        }
        if (!SecurityConstants.TOKEN_TYPE_ACCESS.equals(jwtTokenProvider.getTokenType(token))) {
            return unauthorizedResponse(exchange, "登录凭证类型错误");
        }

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

    private boolean isWhitelisted(String path, HttpMethod method) {
        boolean alwaysPublic = WHITELIST.stream().anyMatch(pattern -> pathMatcher.match(pattern, path));
        boolean publicRead = HttpMethod.GET.equals(method)
                && PUBLIC_GET_PATHS.stream().anyMatch(pattern -> pathMatcher.match(pattern, path));
        return alwaysPublic || publicRead;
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
        String body = "{\"code\":401,\"message\":\"" + message + "\",\"timestamp\":"
                + System.currentTimeMillis() + "}";
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }
}
