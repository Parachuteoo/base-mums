package com.base.mums.common.security.aspect;

import com.base.mums.common.core.exception.ForbiddenException;
import com.base.mums.common.security.annotation.RequiresPermission;
import com.base.mums.common.security.annotation.RequiresRole;
import com.base.mums.common.security.context.UserContextHolder;
import com.base.mums.common.security.model.LoginUser;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Aspect
@Component
public class PermissionAspect {

    @Before("@annotation(requiresPermission)")
    public void checkPermission(RequiresPermission requiresPermission) {
        LoginUser currentUser = UserContextHolder.getCurrentUser();
        if (currentUser == null) {
            throw new ForbiddenException("未登录");
        }

        List<String> roles = currentUser.getRoles();
        if (roles != null && roles.contains("SUPER_ADMIN")) {
            return;
        }

        String required = requiresPermission.value();
        List<String> permissions = currentUser.getPermissions();
        if (permissions == null || !permissions.contains(required)) {
            log.warn("User {} lacks permission: {}", currentUser.getUsername(), required);
            throw new ForbiddenException("无权限: " + required);
        }
    }

    @Before("@annotation(requiresRole)")
    public void checkRole(RequiresRole requiresRole) {
        LoginUser currentUser = UserContextHolder.getCurrentUser();
        if (currentUser == null) {
            throw new ForbiddenException("未登录");
        }

        String required = requiresRole.value();
        List<String> roles = currentUser.getRoles();
        if (roles != null && roles.contains("SUPER_ADMIN")) {
            return;
        }
        if (roles == null || !roles.contains(required)) {
            log.warn("User {} lacks role: {}", currentUser.getUsername(), required);
            throw new ForbiddenException("需要角色: " + required);
        }
    }
}
