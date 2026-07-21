-- 后台固定双角色治理：SUPER_ADMIN（系统保护）与 ADMIN（按岗授权）
-- VISITOR 继续作为小程序用户身份存在，但不参与后台角色管理，也不持有后台权限。

START TRANSACTION;

-- 旧系统把 ADMIN 当作超级管理员；首次迁移时原位升级，以保留已有用户和权限关联。
UPDATE auth_db.sys_role r
SET r.role_code = 'SUPER_ADMIN',
    r.role_name = CONVERT(0xE8B685E7BAA7E7AEA1E79086E59198 USING utf8mb4),
    r.description = CONVERT(0xE7B3BBE7BB9FE4BF9DE68AA4E8A792E889B2EFBC8CE6B0B8E4B985E68BA5E69C89E585A8E983A8E590AFE794A8E69D83E99990 USING utf8mb4),
    r.status = 1,
    r.sort_order = 0,
    r.update_time = NOW()
WHERE r.role_code = 'ADMIN'
  AND r.deleted = 0
  AND NOT EXISTS (
      SELECT 1
      FROM (SELECT role_code, deleted FROM auth_db.sys_role) existing_role
      WHERE existing_role.role_code = 'SUPER_ADMIN' AND existing_role.deleted = 0
  );

-- 普通管理员是可由超级管理员分配权限的唯一后台岗位。
SET @next_role_id := (SELECT COALESCE(MAX(id), 0) + 1 FROM auth_db.sys_role);
INSERT INTO auth_db.sys_role
    (id, role_code, role_name, description, status, sort_order, create_time, update_time, deleted)
SELECT @next_role_id, 'ADMIN',
       CONVERT(0xE7AEA1E79086E59198 USING utf8mb4),
       CONVERT(0xE794B1E8B685E7BAA7E7AEA1E79086E59198E68C89E5B297E4BD8DE58886E9858DE69D83E99990 USING utf8mb4),
       1, 10, NOW(), NOW(), 0
WHERE NOT EXISTS (
    SELECT 1 FROM auth_db.sys_role WHERE role_code = 'ADMIN' AND deleted = 0
);

UPDATE auth_db.sys_role
SET role_name = CONVERT(0xE8B685E7BAA7E7AEA1E79086E59198 USING utf8mb4),
    description = CONVERT(0xE7B3BBE7BB9FE4BF9DE68AA4E8A792E889B2EFBC8CE6B0B8E4B985E68BA5E69C89E585A8E983A8E590AFE794A8E69D83E99990 USING utf8mb4),
    status = 1, sort_order = 0
WHERE role_code = 'SUPER_ADMIN' AND deleted = 0;

UPDATE auth_db.sys_role
SET role_name = CONVERT(0xE7AEA1E79086E59198 USING utf8mb4),
    description = CONVERT(0xE794B1E8B685E7BAA7E7AEA1E79086E59198E68C89E5B297E4BD8DE58886E9858DE69D83E99990 USING utf8mb4),
    status = 1, sort_order = 10
WHERE role_code = 'ADMIN' AND deleted = 0;

SET @super_role_id := (SELECT id FROM auth_db.sys_role WHERE role_code = 'SUPER_ADMIN' AND deleted = 0 LIMIT 1);
SET @visitor_role_id := (SELECT id FROM auth_db.sys_role WHERE role_code = 'VISITOR' AND deleted = 0 LIMIT 1);

-- 固定角色不再提供增删改；历史权限停用后不会出现在授权树或登录权限中。
UPDATE auth_db.sys_permission
SET status = 0, update_time = NOW()
WHERE permission_code IN (
    'role:add', 'role:edit', 'role:delete',
    'permission:add', 'permission:edit', 'permission:delete'
) AND deleted = 0;

-- 观众没有任何后台权限。
DELETE FROM auth_db.sys_role_permission WHERE role_id = @visitor_role_id;

-- 超级管理员权限由系统托管，始终同步全部启用权限。
DELETE FROM auth_db.sys_role_permission WHERE role_id = @super_role_id;
SET @rp_base := (SELECT COALESCE(MAX(id), 0) FROM auth_db.sys_role_permission);
INSERT INTO auth_db.sys_role_permission (id, role_id, permission_id)
SELECT @rp_base + ROW_NUMBER() OVER (ORDER BY p.id), @super_role_id, p.id
FROM auth_db.sys_permission p
WHERE p.deleted = 0 AND p.status = 1;

-- 内置 admin 账号只绑定超级管理员，避免同时继承普通管理员的可变授权。
SET @admin_user_id := (SELECT id FROM auth_db.sys_user WHERE username = 'admin' AND deleted = 0 LIMIT 1);
DELETE FROM auth_db.sys_user_role WHERE user_id = @admin_user_id;
SET @ur_id := (SELECT COALESCE(MAX(id), 0) + 1 FROM auth_db.sys_user_role);
INSERT INTO auth_db.sys_user_role (id, user_id, role_id)
SELECT @ur_id, @admin_user_id, @super_role_id
WHERE @admin_user_id IS NOT NULL AND @super_role_id IS NOT NULL;

COMMIT;
