package com.base.mums.auth.app.service;

import com.base.mums.auth.app.dto.PageResult;
import com.base.mums.auth.app.dto.PermissionDTO;
import com.base.mums.auth.app.dto.RoleCreateCommand;
import com.base.mums.auth.app.dto.RoleDTO;
import com.base.mums.auth.app.dto.RolePageQuery;
import com.base.mums.auth.app.dto.RoleUpdateCommand;

import java.util.List;

public interface RoleService {

    PageResult<RoleDTO> findPage(RolePageQuery q);

    List<RoleDTO> findAll();

    RoleDTO findById(Long id);

    RoleDTO create(RoleCreateCommand cmd);

    RoleDTO update(RoleUpdateCommand cmd);

    void delete(Long id);

    void assignPermissions(Long roleId, List<Long> permissionIds);

    List<PermissionDTO> getRolePermissions(Long roleId);
}
