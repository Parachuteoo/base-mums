package com.base.mums.auth.infrastructure.gateway;

import com.base.mums.auth.domain.gateway.AuthGateway;
import com.base.mums.common.security.constant.SecurityConstants;
import com.base.mums.common.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class AuthGatewayImpl implements AuthGateway {

    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public String encryptPassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    @Override
    public boolean matchesPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    @Override
    public String generateAccessToken(Long userId, String username, List<String> roles) {
        return jwtTokenProvider.generateAccessToken(userId, username, roles);
    }

    @Override
    public String generateRefreshToken(Long userId) {
        return jwtTokenProvider.generateRefreshToken(userId);
    }

    @Override
    public void blacklistToken(String token, long ttlSeconds) {
        stringRedisTemplate.opsForValue().set(
                SecurityConstants.TOKEN_BLACKLIST_PREFIX + token,
                "1",
                ttlSeconds,
                TimeUnit.SECONDS
        );
    }

    @Override
    public boolean isTokenBlacklisted(String token) {
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(
                SecurityConstants.TOKEN_BLACKLIST_PREFIX + token));
    }

    @Override
    public void cacheUserPermissions(Long userId, List<String> permissions) {
        String key = SecurityConstants.USER_PERMISSIONS_PREFIX + userId;
        if (permissions != null && !permissions.isEmpty()) {
            stringRedisTemplate.opsForSet().add(key, permissions.toArray(new String[0]));
            stringRedisTemplate.expire(key, 7200, TimeUnit.SECONDS);
        }
    }

    @Override
    public List<String> getUserPermissions(Long userId) {
        Set<String> members = stringRedisTemplate.opsForSet()
                .members(SecurityConstants.USER_PERMISSIONS_PREFIX + userId);
        return members != null ? List.copyOf(members) : List.of();
    }

    @Override
    public void cacheUserRoles(Long userId, List<String> roles) {
        String key = SecurityConstants.USER_ROLES_PREFIX + userId;
        if (roles != null && !roles.isEmpty()) {
            stringRedisTemplate.opsForSet().add(key, roles.toArray(new String[0]));
            stringRedisTemplate.expire(key, 7200, TimeUnit.SECONDS);
        }
    }

    @Override
    public List<String> getUserRoles(Long userId) {
        Set<String> members = stringRedisTemplate.opsForSet()
                .members(SecurityConstants.USER_ROLES_PREFIX + userId);
        return members != null ? List.copyOf(members) : List.of();
    }

    @Override
    public long getTokenRemainingTime(String token) {
        return jwtTokenProvider.getRemainingTime(token);
    }

    @Override
    public Long getUserIdFromToken(String token) {
        return jwtTokenProvider.getUserId(token);
    }

    @Override
    public String getTokenType(String token) {
        return jwtTokenProvider.getTokenType(token);
    }
}
