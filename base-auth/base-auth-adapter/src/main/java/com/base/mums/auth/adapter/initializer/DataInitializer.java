package com.base.mums.auth.adapter.initializer;

import com.base.mums.auth.domain.gateway.AuthGateway;
import com.base.mums.auth.domain.permission.Permission;
import com.base.mums.auth.domain.permission.PermissionRepository;
import com.base.mums.auth.domain.role.Role;
import com.base.mums.auth.domain.role.RoleRepository;
import com.base.mums.auth.domain.user.User;
import com.base.mums.auth.domain.user.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final AuthGateway authGateway;

    /** 默认权限：编码 → 名称 */
    private static final Map<String, String> DEFAULT_PERMISSIONS = new LinkedHashMap<>();

    static {
        // 展览管理
        DEFAULT_PERMISSIONS.put("exhibition:list", "展览列表");
        DEFAULT_PERMISSIONS.put("exhibition:add", "创建展览");
        DEFAULT_PERMISSIONS.put("exhibition:edit", "编辑展览");
        DEFAULT_PERMISSIONS.put("exhibition:delete", "删除展览");
        DEFAULT_PERMISSIONS.put("exhibition:publish", "发布展览");
        DEFAULT_PERMISSIONS.put("exhibition:close", "关闭展览");
        // 时段管理
        DEFAULT_PERMISSIONS.put("timeslot:add", "创建时段");
        DEFAULT_PERMISSIONS.put("timeslot:delete", "删除时段");
        // 票价管理
        DEFAULT_PERMISSIONS.put("ticket:add", "创建票价");
        DEFAULT_PERMISSIONS.put("ticket:edit", "编辑票价");
        DEFAULT_PERMISSIONS.put("ticket:delete", "删除票价");
        // 用户管理（Phase 1）
        DEFAULT_PERMISSIONS.put("user:list", "用户列表");
        DEFAULT_PERMISSIONS.put("user:add", "创建用户");
        DEFAULT_PERMISSIONS.put("user:edit", "编辑用户");
        DEFAULT_PERMISSIONS.put("user:delete", "删除用户");
        // 角色管理
        DEFAULT_PERMISSIONS.put("role:list", "角色列表");
        DEFAULT_PERMISSIONS.put("role:add", "创建角色");
        DEFAULT_PERMISSIONS.put("role:edit", "编辑角色");
        DEFAULT_PERMISSIONS.put("role:delete", "删除角色");
        // 权限管理
        DEFAULT_PERMISSIONS.put("permission:list", "权限列表");
        DEFAULT_PERMISSIONS.put("permission:add", "创建权限");
        DEFAULT_PERMISSIONS.put("permission:edit", "编辑权限");
        DEFAULT_PERMISSIONS.put("permission:delete", "删除权限");
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 1. 确保基础权限存在
        initPermissions();

        // 2. 确保 ADMIN 角色存在
        Role role = roleRepository.findByRoleCode("ADMIN").orElseGet(() -> {
            Role r = new Role();
            r.setRoleCode("ADMIN");
            r.setRoleName("系统管理员");
            r.setDescription("超级管理员");
            r.setStatus(1);
            r.setSortOrder(0);
            roleRepository.save(r);
            return r;
        });

        // 3. 确保 ADMIN 拥有所有权限
        List<Permission> allPermissions = permissionRepository.findAll();
        if (!allPermissions.isEmpty()) {
            List<Permission> rolePermissions = permissionRepository.findByRoleId(role.getId());
            if (rolePermissions.size() < allPermissions.size()) {
                roleRepository.removeRolePermissions(role.getId());
                for (Permission p : allPermissions) {
                    roleRepository.addRolePermission(role.getId(), p.getId());
                }
                log.info("Assigned {} permissions to ADMIN role", allPermissions.size());
            }
        }

        // 4. 确保 admin 用户存在
        User user = userRepository.findByUsername("admin").orElseGet(() -> {
            String encryptedPassword = authGateway.encryptPassword("admin123");
            User u = new User();
            u.setUsername("admin");
            u.setPassword(encryptedPassword);
            u.setNickname("Administrator");
            u.setStatus(1);
            userRepository.save(u);
            return u;
        });

        // 5. 确保 admin 关联了 ADMIN 角色（修复 Phase 1 Bug #6 遗留数据）
        if (userRepository.findByRoleId(role.getId()).stream()
                .noneMatch(u -> u.getId().equals(user.getId()))) {
            userRepository.addUserRole(user.getId(), role.getId());
            log.info("Fixed: admin user linked to ADMIN role");
        }

        log.info("Data initialization complete");
    }

    private void initPermissions() {
        for (Map.Entry<String, String> entry : DEFAULT_PERMISSIONS.entrySet()) {
            String code = entry.getKey();
            if (permissionRepository.findByCode(code).isEmpty()) {
                Permission p = new Permission();
                p.setParentId(0L);
                p.setPermissionCode(code);
                p.setPermissionName(entry.getValue());
                p.setPermissionType(3); // API 类型
                p.setStatus(1);
                p.setSortOrder(0);
                permissionRepository.save(p);
                log.debug("Created permission: {}", code);
            }
        }
    }
}
