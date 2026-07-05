package com.base.mums.common.security.constant;

public final class SecurityConstants {

    private SecurityConstants() {
    }

    /** Token黑名单 Redis Key前缀 */
    public static final String TOKEN_BLACKLIST_PREFIX = "auth:token:blacklist:";

    /** 用户权限缓存 Redis Key前缀 */
    public static final String USER_PERMISSIONS_PREFIX = "auth:user:permissions:";

    /** 用户角色缓存 Redis Key前缀 */
    public static final String USER_ROLES_PREFIX = "auth:user:roles:";

    /** Refresh Token Redis Key前缀 */
    public static final String REFRESH_TOKEN_PREFIX = "auth:refresh:";

    /** 登录重试计数 Redis Key前缀 */
    public static final String LOGIN_RETRY_PREFIX = "auth:login:retry:";

    /** 最大登录重试次数 */
    public static final int MAX_LOGIN_RETRY = 5;

    /** 登录锁定分钟数 */
    public static final int LOGIN_LOCK_MINUTES = 30;

    /** Token类型 */
    public static final String TOKEN_TYPE_ACCESS = "ACCESS";
    public static final String TOKEN_TYPE_REFRESH = "REFRESH";
}
