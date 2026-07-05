package com.base.mums.auth.app.service.impl;

import com.base.mums.auth.app.assembler.PermissionAssembler;
import com.base.mums.auth.app.assembler.RoleAssembler;
import com.base.mums.auth.app.dto.PageResult;
import com.base.mums.auth.app.dto.PermissionDTO;
import com.base.mums.auth.app.dto.RoleCreateCommand;
import com.base.mums.auth.app.dto.RoleDTO;
import com.base.mums.auth.app.dto.RolePageQuery;
import com.base.mums.auth.app.dto.RoleUpdateCommand;
import com.base.mums.auth.app.service.RoleService;
import com.base.mums.auth.domain.permission.Permission;
import com.base.mums.auth.domain.permission.PermissionRepository;
import com.base.mums.auth.domain.role.Role;
import com.base.mums.auth.domain.role.RoleRepository;
import com.base.mums.auth.domain.user.User;
import com.base.mums.auth.domain.user.UserRepository;
import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.common.core.result.ResultCode;
import com.base.mums.common.core.util.TreeUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PermissionRepository permissionRepository;
    private final RoleAssembler roleAssembler;
    private final PermissionAssembler permissionAssembler;

    @Override
    @Transactional(readOnly = true)
    public PageResult<RoleDTO> findPage(RolePageQuery q) {
        int pageNum = q.getPageNum() != null ? q.getPageNum() : 1;
        int pageSize = q.getPageSize() != null ? q.getPageSize() : 10;

        long total = roleRepository.count(q.getKeyword());
        List<Role> roles = roleRepository.findList(q.getKeyword(), (long) pageNum, (long) pageSize);
        List<RoleDTO> dtoList = roleAssembler.toDTOList(roles);

        return PageResult.of(total, (long) pageNum, (long) pageSize, dtoList);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleDTO> findAll() {
        List<Role> roles = roleRepository.findAll();
        return roleAssembler.toDTOList(roles);
    }

    @Override
    @Transactional(readOnly = true)
    public RoleDTO findById(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.ROLE_NOT_FOUND));
        return roleAssembler.toDTO(role);
    }

    @Override
    public RoleDTO create(RoleCreateCommand cmd) {
        // Check duplicate roleCode
        if (roleRepository.findByRoleCode(cmd.getRoleCode()).isPresent()) {
            throw new BusinessException(ResultCode.ROLE_CODE_DUPLICATE);
        }

        Role role = roleAssembler.toDomain(cmd);
        role.setStatus(1);
        roleRepository.save(role);
        return roleAssembler.toDTO(role);
    }

    @Override
    public RoleDTO update(RoleUpdateCommand cmd) {
        Role existing = roleRepository.findById(cmd.getId())
                .orElseThrow(() -> new BusinessException(ResultCode.ROLE_NOT_FOUND));

        // Update only non-null fields
        if (cmd.getRoleName() != null) {
            existing.setRoleName(cmd.getRoleName());
        }
        if (cmd.getDescription() != null) {
            existing.setDescription(cmd.getDescription());
        }
        if (cmd.getStatus() != null) {
            existing.setStatus(cmd.getStatus());
        }
        if (cmd.getSortOrder() != null) {
            existing.setSortOrder(cmd.getSortOrder());
        }

        roleRepository.updateById(existing);
        return roleAssembler.toDTO(existing);
    }

    @Override
    public void delete(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.ROLE_NOT_FOUND));

        // Check if role has users assigned
        List<User> usersWithRole = userRepository.findByRoleId(id);
        if (usersWithRole != null && !usersWithRole.isEmpty()) {
            throw new BusinessException(ResultCode.ROLE_HAS_USERS);
        }

        // Delete role-permission associations
        roleRepository.removeRolePermissions(id);

        // Delete role
        roleRepository.deleteById(id);
    }

    @Override
    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        if (roleRepository.findById(roleId).isEmpty()) {
            throw new BusinessException(ResultCode.ROLE_NOT_FOUND);
        }

        // Remove existing role-permission associations
        roleRepository.removeRolePermissions(roleId);

        // Assign new permissions
        if (permissionIds != null && !permissionIds.isEmpty()) {
            for (Long permissionId : permissionIds) {
                if (permissionRepository.findById(permissionId).isPresent()) {
                    roleRepository.addRolePermission(roleId, permissionId);
                }
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionDTO> getRolePermissions(Long roleId) {
        List<Permission> permissions = permissionRepository.findByRoleId(roleId);
        List<PermissionDTO> dtoList = permissionAssembler.toDTOList(permissions);

        // Build tree
        return TreeUtils.buildTree(dtoList,
                PermissionDTO::getId,
                PermissionDTO::getParentId,
                PermissionDTO::setChildren,
                0L);
    }
}
