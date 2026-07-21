USE auth_db;

-- 独立权限定义页已收口到角色管理；这组权限不再对应任何后台入口。
DELETE rp
FROM sys_role_permission rp
JOIN sys_permission p ON p.id = rp.permission_id
WHERE p.permission_code IN ('permission:list', 'permission:add', 'permission:edit', 'permission:delete');

UPDATE sys_permission
SET status = 0,
    deleted = 1,
    update_time = CURRENT_TIMESTAMP
WHERE permission_code IN ('permission:list', 'permission:add', 'permission:edit', 'permission:delete')
  AND deleted = 0;

-- 修复历史数据中被重复转码的讲解员权限名称。
UPDATE sys_permission
SET permission_name = '讲解员列表',
    update_time = CURRENT_TIMESTAMP
WHERE permission_code = 'guide:list'
  AND deleted = 0
  AND permission_name <> '讲解员列表';

-- 补齐后台菜单实际依赖、但历史权限目录缺失的权限。
UPDATE sys_permission
SET permission_name = CASE permission_code
        WHEN 'order:list' THEN '票务订单'
        WHEN 'verify:list' THEN '入馆核销'
        WHEN 'coupon:manage' THEN '优惠券管理'
        WHEN 'report:view' THEN '数据报表'
    END,
    permission_type = 3,
    status = 1,
    deleted = 0,
    update_time = CURRENT_TIMESTAMP
WHERE permission_code IN ('order:list', 'verify:list', 'coupon:manage', 'report:view');

INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort_order, status, deleted)
SELECT seed.id, 0, 'order:list', '票务订单', 3, 0, 1, 0
FROM (SELECT COALESCE(MAX(id), 0) + 1 AS id FROM sys_permission) seed
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'order:list');

INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort_order, status, deleted)
SELECT seed.id, 0, 'verify:list', '入馆核销', 3, 0, 1, 0
FROM (SELECT COALESCE(MAX(id), 0) + 1 AS id FROM sys_permission) seed
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'verify:list');

INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort_order, status, deleted)
SELECT seed.id, 0, 'coupon:manage', '优惠券管理', 3, 0, 1, 0
FROM (SELECT COALESCE(MAX(id), 0) + 1 AS id FROM sys_permission) seed
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'coupon:manage');

INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort_order, status, deleted)
SELECT seed.id, 0, 'report:view', '数据报表', 3, 0, 1, 0
FROM (SELECT COALESCE(MAX(id), 0) + 1 AS id FROM sys_permission) seed
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'report:view');

-- 当前超级管理员同步获得新增目录项；其他角色仍由角色管理页面按需分配。
INSERT INTO sys_role_permission (id, role_id, permission_id)
SELECT seed.max_id + ROW_NUMBER() OVER (ORDER BY p.id), r.id, p.id
FROM sys_role r
JOIN sys_permission p ON p.permission_code IN ('order:list', 'verify:list', 'coupon:manage', 'report:view') AND p.deleted = 0
CROSS JOIN (SELECT COALESCE(MAX(id), 0) AS max_id FROM sys_role_permission) seed
WHERE r.role_code = 'ADMIN'
  AND r.deleted = 0
  AND NOT EXISTS (
      SELECT 1 FROM sys_role_permission rp
      WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );
