package com.base.mums.auth.app.service.impl;

import com.base.mums.auth.app.assembler.UserAssembler;
import com.base.mums.auth.app.dto.LoginCommand;
import com.base.mums.auth.app.dto.LoginResultDTO;
import com.base.mums.auth.app.dto.TokenRefreshCommand;
import com.base.mums.auth.app.dto.UserDTO;
import com.base.mums.auth.app.service.AuthService;
import com.base.mums.auth.domain.gateway.AuthGateway;
import com.base.mums.auth.domain.permission.Permission;
import com.base.mums.auth.domain.permission.PermissionRepository;
import com.base.mums.auth.domain.role.Role;
import com.base.mums.auth.domain.role.RoleRepository;
import com.base.mums.auth.domain.user.User;
import com.base.mums.auth.domain.user.UserRepository;
import com.base.mums.common.core.constant.GlobalConstants;
import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.common.core.result.ResultCode;
import com.base.mums.common.security.constant.SecurityConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final AuthGateway authGateway;
    private final UserAssembler userAssembler;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public LoginResultDTO login(LoginCommand cmd) {
        // 1. Find user by username
        User user = userRepository.findByUsername(cmd.getUsername())
                .orElseThrow(() -> new BusinessException(ResultCode.USER_NOT_FOUND));

        // 2. Check if user is active
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }

        // 3. Check login retry count
        String retryKey = SecurityConstants.LOGIN_RETRY_PREFIX + cmd.getUsername();
        String retryCountStr = stringRedisTemplate.opsForValue().get(retryKey);
        int retryCount = retryCountStr != null ? Integer.parseInt(retryCountStr) : 0;
        if (retryCount >= SecurityConstants.MAX_LOGIN_RETRY) {
            throw new BusinessException(ResultCode.ACCOUNT_LOCKED);
        }

        // 4. Verify password
        if (!authGateway.matchesPassword(cmd.getPassword(), user.getPassword())) {
            // Atomically increment retry count and set expiry
            // INCR creates the key if it doesn't exist; EXPIRE prevents permanent lock
            Long count = stringRedisTemplate.opsForValue().increment(retryKey);
            if (count != null && count == 1) {
                // First failure: key just created, set TTL
                stringRedisTemplate.expire(retryKey, SecurityConstants.LOGIN_LOCK_MINUTES, TimeUnit.MINUTES);
            } else {
                // Subsequent failures: refresh TTL
                stringRedisTemplate.expire(retryKey, SecurityConstants.LOGIN_LOCK_MINUTES, TimeUnit.MINUTES);
            }
            throw new BusinessException(ResultCode.BAD_CREDENTIALS);
        }

        // 5. On success: clear retry count
        stringRedisTemplate.delete(retryKey);

        return issueTokens(user);
    }

    @Override
    @Transactional
    public LoginResultDTO wechatLogin(String openId) {
        if (!StringUtils.hasText(openId)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "微信用户标识不能为空");
        }

        String username = buildWechatUsername(openId);
        User user = userRepository.findByUsername(username)
                .orElseGet(() -> createWechatUser(username));

        if (!user.isActive()) {
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }

        Role visitorRole = roleRepository.findByRoleCode("VISITOR")
                .orElseGet(this::createVisitorRole);
        boolean hasVisitorRole = roleRepository.findByUserId(user.getId()).stream()
                .anyMatch(role -> "VISITOR".equals(role.getRoleCode()));
        if (!hasVisitorRole) {
            userRepository.addUserRole(user.getId(), visitorRole.getId());
        }

        return issueTokens(user);
    }

    private User createWechatUser(String username) {
        User user = User.builder()
                .username(username)
                .password(authGateway.encryptPassword(UUID.randomUUID().toString()))
                .nickname("微信观众")
                .status(1)
                .deleted(0)
                .build();
        return userRepository.save(user);
    }

    private Role createVisitorRole() {
        Role role = Role.builder()
                .roleCode("VISITOR")
                .roleName("观众")
                .description("微信小程序观众")
                .status(1)
                .sortOrder(100)
                .deleted(0)
                .build();
        return roleRepository.save(role);
    }

    private String buildWechatUsername(String openId) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(openId.getBytes(StandardCharsets.UTF_8));
            return "wx_" + HexFormat.of().formatHex(digest, 0, 16);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    private LoginResultDTO issueTokens(User user) {
        List<Role> roles = roleRepository.findByUserId(user.getId());
        List<String> roleCodes = roles.stream()
                .map(Role::getRoleCode)
                .collect(Collectors.toList());
        List<String> permissionCodes = roles.stream()
                .flatMap(role -> permissionRepository.findByRoleId(role.getId()).stream())
                .map(Permission::getPermissionCode)
                .distinct()
                .collect(Collectors.toList());

        String accessToken = authGateway.generateAccessToken(user.getId(), user.getUsername(), roleCodes);
        String refreshToken = authGateway.generateRefreshToken(user.getId());
        Long expiresIn = authGateway.getTokenRemainingTime(accessToken);

        authGateway.cacheUserRoles(user.getId(), roleCodes);
        authGateway.cacheUserPermissions(user.getId(), permissionCodes);

        UserDTO userDTO = userAssembler.toDTO(user);
        userDTO.setRoleCodes(roleCodes);

        return LoginResultDTO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(expiresIn)
                .userInfo(userDTO)
                .build();
    }

    @Override
    public void logout(String token) {
        long remainingTime = authGateway.getTokenRemainingTime(token);
        authGateway.blacklistToken(token, remainingTime);
    }

    @Override
    public LoginResultDTO refreshToken(TokenRefreshCommand cmd) {
        String refreshToken = cmd.getRefreshToken();

        // 1. Check if token is blacklisted
        if (authGateway.isTokenBlacklisted(refreshToken)) {
            throw new BusinessException(ResultCode.TOKEN_BLACKLISTED);
        }

        // 1.5 Validate token type is REFRESH
        if (!authGateway.getTokenType(refreshToken).equals(SecurityConstants.TOKEN_TYPE_REFRESH)) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }
        // 2. Get userId from token
        Long userId = authGateway.getUserIdFromToken(refreshToken);

        // 3. Find user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ResultCode.USER_NOT_FOUND));

        // 4. Get remaining TTL and blacklist old refresh token
        long remainingTime = authGateway.getTokenRemainingTime(refreshToken);
        authGateway.blacklistToken(refreshToken, remainingTime);

        // 5. Get user roles for new access token
        List<Role> roles = roleRepository.findByUserId(user.getId());
        List<String> roleCodes = roles.stream()
                .map(Role::getRoleCode)
                .collect(Collectors.toList());

        // 6. Generate new tokens
        String newAccessToken = authGateway.generateAccessToken(user.getId(), user.getUsername(), roleCodes);
        String newRefreshToken = authGateway.generateRefreshToken(user.getId());
        Long expiresIn = authGateway.getTokenRemainingTime(newAccessToken);

        // 6. Return new LoginResultDTO
        UserDTO userDTO = userAssembler.toDTO(user);

        return LoginResultDTO.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .expiresIn(expiresIn)
                .userInfo(userDTO)
                .build();
    }
}
