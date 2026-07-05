package com.base.mums.common.security.context;

import com.base.mums.common.security.model.LoginUser;

import java.util.List;

/**
 * 用户上下文持有者（ThreadLocal实现）
 */
public final class UserContextHolder {

    private UserContextHolder() {
    }

    private static final ThreadLocal<LoginUser> USER_CONTEXT = new ThreadLocal<>();

    public static void setCurrentUser(LoginUser user) {
        USER_CONTEXT.set(user);
    }

    public static LoginUser getCurrentUser() {
        return USER_CONTEXT.get();
    }

    public static Long getCurrentUserId() {
        LoginUser user = USER_CONTEXT.get();
        return user != null ? user.getUserId() : null;
    }

    public static String getCurrentUsername() {
        LoginUser user = USER_CONTEXT.get();
        return user != null ? user.getUsername() : null;
    }

    @SuppressWarnings("unchecked")
    public static List<String> getCurrentRoles() {
        LoginUser user = USER_CONTEXT.get();
        return user != null ? user.getRoles() : List.of();
    }

    public static void clear() {
        USER_CONTEXT.remove();
    }
}
