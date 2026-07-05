package com.base.mums.auth.domain.permission;

import java.util.List;
import java.util.Optional;

public interface PermissionRepository {

    Permission save(Permission permission);

    Optional<Permission> findById(Long id);

    List<Permission> findAll();

    List<Permission> findByRoleId(Long roleId);

    List<Permission> findByUserId(Long userId);

    int updateById(Permission permission);

    int deleteById(Long id);

    Optional<Permission> findByCode(String permissionCode);

    boolean existsByPermissionCode(String permissionCode);
}
