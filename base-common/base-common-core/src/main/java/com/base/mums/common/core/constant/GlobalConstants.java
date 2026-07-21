package com.base.mums.common.core.constant;

import java.util.Set;

/**
 * 全局常量
 */
public final class GlobalConstants {

    private GlobalConstants() {
    }

    /** 默认页码 */
    public static final int DEFAULT_PAGE_NUM = 1;

    /** 默认每页条数 */
    public static final int DEFAULT_PAGE_SIZE = 10;

    /** 最大每页条数 */
    public static final int MAX_PAGE_SIZE = 100;

    /** Token请求头 */
    public static final String TOKEN_HEADER = "Authorization";

    /** Token前缀 */
    public static final String TOKEN_PREFIX = "Bearer ";

    /** 用户ID请求头（网关转发） */
    public static final String USER_ID_HEADER = "X-User-Id";

    /** 用户名请求头（网关转发） */
    public static final String USERNAME_HEADER = "X-User-Username";

    /** 用户角色请求头（网关转发） */
    public static final String USER_ROLES_HEADER = "X-User-Roles";

    /** 链路追踪ID请求头 */
    public static final String TRACE_ID_HEADER = "X-Trace-Id";

    /** 超级管理员角色编码 */
    public static final String ADMIN_ROLE_CODE = "ADMIN";

    /** 超级管理员角色编码 */
    public static final String SUPER_ADMIN_ROLE_CODE = "SUPER_ADMIN";

    /** 所有可以进入运营后台的管理岗位 */
    public static final Set<String> BACKOFFICE_ROLE_CODES =
            Set.of(SUPER_ADMIN_ROLE_CODE, ADMIN_ROLE_CODE);

    public static boolean isBackofficeRole(String roleCode) {
        return roleCode != null && BACKOFFICE_ROLE_CODES.contains(roleCode.trim());
    }
}
