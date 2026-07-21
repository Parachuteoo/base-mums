package com.base.mums.common.security.filter;

import com.base.mums.common.core.constant.GlobalConstants;
import com.base.mums.common.core.result.Result;
import com.base.mums.common.core.result.ResultCode;
import com.base.mums.common.security.constant.SecurityConstants;
import com.base.mums.common.security.context.UserContextHolder;
import com.base.mums.common.security.jwt.JwtTokenProvider;
import com.base.mums.common.security.model.LoginUser;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication.Type;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@ConditionalOnWebApplication(type = Type.SERVLET)
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final StringRedisTemplate stringRedisTemplate;

    private final List<String> ignoreUrls = List.of(
            "/api/auth/login",
            "/api/auth/wechat/login",
            "/api/auth/refresh",
            "/api/exhibition/published",
            "/api/timeslot/available",
            "/api/coupon/flash-sales/active",
            "/api/ticket/validate/**",
            "/api/ticket/verify/**",
            "/api/timeslot/internal/**",
            "/v3/api-docs/**",
            "/doc.html",
            "/webjars/**",
            "/swagger-ui/**",
            "/swagger-resources/**"
    );

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return ignoreUrls.stream().anyMatch(pattern -> pathMatcher.match(pattern, path));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                     HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {
        String token = extractToken(request);

        if (!StringUtils.hasText(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // 检查黑名单
            String blacklistKey = SecurityConstants.TOKEN_BLACKLIST_PREFIX + token;
            if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(blacklistKey))) {
                writeUnauthorizedResponse(response, ResultCode.TOKEN_BLACKLISTED);
                return;
            }

            // 验证Token
            if (!jwtTokenProvider.validateToken(token)) {
                writeUnauthorizedResponse(response, ResultCode.TOKEN_INVALID);
                return;
            }

            // 只允许访问Token通过
            if (!SecurityConstants.TOKEN_TYPE_ACCESS.equals(jwtTokenProvider.getTokenType(token))) {
                writeUnauthorizedResponse(response, ResultCode.TOKEN_INVALID);
                return;
            }

            // 构建认证对象
            Long userId = jwtTokenProvider.getUserId(token);
            String username = jwtTokenProvider.getUsername(token);
            List<String> roles = jwtTokenProvider.getRoles(token);

            // 从 Redis 加载用户的权限列表（Auth Service 登录时缓存）
            List<String> permissions = loadUserPermissions(userId);

            LoginUser loginUser = LoginUser.builder()
                    .userId(userId)
                    .username(username)
                    .roles(roles)
                    .permissions(permissions)
                    .status(1)
                    .build();

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);
            UserContextHolder.setCurrentUser(loginUser);

            filterChain.doFilter(request, response);
        } catch (Exception e) {
            log.error("JWT authentication failed: {}", e.getMessage());
            writeUnauthorizedResponse(response, ResultCode.TOKEN_INVALID);
        } finally {
            UserContextHolder.clear();
        }
    }

    private List<String> loadUserPermissions(Long userId) {
        try {
            String key = SecurityConstants.USER_PERMISSIONS_PREFIX + userId;
            Set<String> members = stringRedisTemplate.opsForSet().members(key);
            return members != null ? List.copyOf(members) : List.of();
        } catch (Exception e) {
            log.warn("Failed to load permissions for user {}: {}", userId, e.getMessage());
            return List.of();
        }
    }

    private String extractToken(HttpServletRequest request) {
        // 先从Header获取
        String bearerToken = request.getHeader(GlobalConstants.TOKEN_HEADER);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(GlobalConstants.TOKEN_PREFIX)) {
            return bearerToken.substring(GlobalConstants.TOKEN_PREFIX.length());
        }
        // 再从参数获取
        String token = request.getParameter("token");
        if (StringUtils.hasText(token)) {
            return token;
        }
        return null;
    }

    private void writeUnauthorizedResponse(HttpServletResponse response, ResultCode resultCode) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        Result<Void> result = Result.fail(resultCode);
        response.getWriter().write(new ObjectMapper().writeValueAsString(result));
    }
}
