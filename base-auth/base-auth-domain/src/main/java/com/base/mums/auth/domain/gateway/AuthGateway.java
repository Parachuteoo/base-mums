package com.base.mums.auth.domain.gateway;

import java.util.List;

/**
 * 领域网关接口：封装身份认证相关的技术细节
 */
public interface AuthGateway {

    /** 加密密码 */
    String encryptPassword(String rawPassword);

    /** 验证密码 */
    boolean matchesPassword(String rawPassword, String encodedPassword);

    /** 生成访问Token */
    String generateAccessToken(Long userId, String username, List<String> roles);

    /** 生成刷新Token */
    String generateRefreshToken(Long userId);

    /** Token加入黑名单 */
    void blacklistToken(String token, long ttlSeconds);

    /** 检查Token是否在黑名单中 */
    boolean isTokenBlacklisted(String token);

    /** 缓存用户权限 */
    void cacheUserPermissions(Long userId, List<String> permissions);

    /** 获取用户缓存权限 */
    List<String> getUserPermissions(Long userId);

    /** 缓存用户角色 */
    void cacheUserRoles(Long userId, List<String> roles);

    /** 获取用户缓存角色 */
    List<String> getUserRoles(Long userId);

    /** 获取Token剩余有效时间（毫秒） */
    long getTokenRemainingTime(String token);

    /** 获取Token类型 */
    String getTokenType(String token);
    /** 从Token获取用户ID */
    Long getUserIdFromToken(String token);
}
