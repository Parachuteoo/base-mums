package com.base.mums.auth.domain.role;

import java.util.List;
import java.util.Optional;

public interface RoleRepository {

    Role save(Role role);

    Optional<Role> findById(Long id);

    Optional<Role> findByRoleCode(String roleCode);

    List<Role> findAll();

    List<Role> findList(String keyword, Long pageNum, Long pageSize);

    long count(String keyword);

    int updateById(Role role);

    int deleteById(Long id);

    List<Role> findByUserId(Long userId);

    /** 移除角色的所有权限关联 */
    void removeRolePermissions(Long roleId);

    /** 添加角色-权限关联 */
    void addRolePermission(Long roleId, Long permissionId);
}
