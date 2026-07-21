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
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements ApplicationRunner {

    private static final String SUPER_ADMIN = "SUPER_ADMIN";
    private static final String ADMIN = "ADMIN";
    private static final Set<String> DEPRECATED_ROLE_PERMISSIONS = Set.of(
            "role:add", "role:edit", "role:delete", "permission:add", "permission:edit", "permission:delete"
    );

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
        DEFAULT_PERMISSIONS.put("exhibition:reopen", "重新开放展览");
        // 时段管理
        DEFAULT_PERMISSIONS.put("timeslot:add", "创建时段");
        DEFAULT_PERMISSIONS.put("timeslot:delete", "删除时段");
        // 票价管理
        DEFAULT_PERMISSIONS.put("ticket:add", "创建票价");
        DEFAULT_PERMISSIONS.put("ticket:edit", "编辑票价");
        DEFAULT_PERMISSIONS.put("ticket:delete", "删除票价");
        DEFAULT_PERMISSIONS.put("order:list", "票务订单");
        DEFAULT_PERMISSIONS.put("verify:list", "入馆核销");
        // 用户管理（Phase 1）
        DEFAULT_PERMISSIONS.put("user:list", "用户列表");
        DEFAULT_PERMISSIONS.put("user:add", "创建用户");
        DEFAULT_PERMISSIONS.put("user:edit", "编辑用户");
        DEFAULT_PERMISSIONS.put("user:delete", "删除用户");

        DEFAULT_PERMISSIONS.put("member:list", "会员列表");
        DEFAULT_PERMISSIONS.put("member:manage", "会员管理");
        DEFAULT_PERMISSIONS.put("guide:list", "讲解员列表");
        DEFAULT_PERMISSIONS.put("coupon:manage", "优惠券管理");
        DEFAULT_PERMISSIONS.put("report:view", "数据报表");
        // 角色管理仅供超级管理员查看；角色本身固定，不提供增删改权限
        DEFAULT_PERMISSIONS.put("role:list", "角色列表");
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 1. 确保基础权限存在
        initPermissions();

        // 2. 将旧版 ADMIN 超管角色平滑迁移为受保护的 SUPER_ADMIN
        Role superAdminRole = roleRepository.findByRoleCode(SUPER_ADMIN).orElseGet(() -> {
            var legacyAdmin = roleRepository.findByRoleCode(ADMIN);
            if (legacyAdmin.isPresent()) {
                Role migrated = legacyAdmin.get();
                migrated.setRoleCode(SUPER_ADMIN);
                migrated.setRoleName("超级管理员");
                migrated.setDescription("系统保护角色，永久拥有全部启用权限");
                migrated.setStatus(1);
                migrated.setSortOrder(0);
                roleRepository.updateById(migrated);
                log.info("Migrated legacy ADMIN role to SUPER_ADMIN");
                return migrated;
            }
            Role r = new Role();
            r.setRoleCode(SUPER_ADMIN);
            r.setRoleName("超级管理员");
            r.setDescription("系统保护角色，永久拥有全部启用权限");
            r.setStatus(1);
            r.setSortOrder(0);
            return roleRepository.save(r);
        });
        superAdminRole.setRoleName("超级管理员");
        superAdminRole.setDescription("系统保护角色，永久拥有全部启用权限");
        superAdminRole.setStatus(1);
        superAdminRole.setSortOrder(0);
        roleRepository.updateById(superAdminRole);

        // 3. 普通管理员是唯一可配置后台岗位，默认不授予权限
        Role adminRole = roleRepository.findByRoleCode(ADMIN).orElseGet(() -> {
            Role r = new Role();
            r.setRoleCode(ADMIN);
            r.setRoleName("管理员");
            r.setDescription("由超级管理员按岗位分配权限");
            r.setStatus(1);
            r.setSortOrder(10);
            return roleRepository.save(r);
        });
        adminRole.setRoleName("管理员");
        adminRole.setDescription("由超级管理员按岗位分配权限");
        adminRole.setStatus(1);
        adminRole.setSortOrder(10);
        roleRepository.updateById(adminRole);

        // 4. 超级管理员的授权每次启动都与全部启用权限同步，禁止人为降权
        List<Permission> activePermissions = permissionRepository.findAll().stream()
                .filter(permission -> Integer.valueOf(1).equals(permission.getStatus()))
                .toList();
        roleRepository.removeRolePermissions(superAdminRole.getId());
        for (Permission permission : activePermissions) {
            roleRepository.addRolePermission(superAdminRole.getId(), permission.getId());
        }

        // 观众仅是前台用户身份，不得持有任何后台功能权限
        roleRepository.findByRoleCode("VISITOR")
                .ifPresent(visitorRole -> roleRepository.removeRolePermissions(visitorRole.getId()));

        // 5. 确保系统超级管理员账号存在
        User user = userRepository.findByUsername("admin").orElseGet(() -> {
            String encryptedPassword = authGateway.encryptPassword("admin123");
            User u = new User();
            u.setUsername("admin");
            u.setPassword(encryptedPassword);
            u.setNickname("Administrator");
            u.setStatus(1);
            u = userRepository.save(u);
            return u;
        });

        // 6. 系统 admin 账号只绑定受保护的超级管理员角色
        List<Role> adminUserRoles = roleRepository.findByUserId(user.getId());
        if (adminUserRoles.size() != 1 || !SUPER_ADMIN.equals(adminUserRoles.get(0).getRoleCode())) {
            userRepository.removeUserRoles(user.getId());
            userRepository.addUserRole(user.getId(), superAdminRole.getId());
            log.info("Protected admin user linked exclusively to SUPER_ADMIN role");
        }

        log.info("Data initialization complete");
    }

    private void initPermissions() {
        for (String code : DEPRECATED_ROLE_PERMISSIONS) {
            permissionRepository.findByCode(code).ifPresent(permission -> {
                if (!Integer.valueOf(0).equals(permission.getStatus())) {
                    permission.setStatus(0);
                    permissionRepository.save(permission);
                    log.info("Disabled deprecated role-governance permission: {}", code);
                }
            });
        }
        for (Map.Entry<String, String> entry : DEFAULT_PERMISSIONS.entrySet()) {
            String code = entry.getKey();
            var existing = permissionRepository.findByCode(code);
            if (existing.isPresent()) {
                Permission permission = existing.get();
                if ("guide:list".equals(code) && !entry.getValue().equals(permission.getPermissionName())) {
                    permission.setPermissionName(entry.getValue());
                    permissionRepository.save(permission);
                    log.info("Repaired permission name: {}", code);
                }
                continue;
            }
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
