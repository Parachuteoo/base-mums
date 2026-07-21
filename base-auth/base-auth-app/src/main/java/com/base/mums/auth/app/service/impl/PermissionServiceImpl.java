package com.base.mums.auth.app.service.impl;

import com.base.mums.auth.app.assembler.PermissionAssembler;
import com.base.mums.auth.app.dto.PermissionCreateCommand;
import com.base.mums.auth.app.dto.PermissionDTO;
import com.base.mums.auth.app.dto.PermissionUpdateCommand;
import com.base.mums.auth.app.service.PermissionService;
import com.base.mums.auth.domain.permission.Permission;
import com.base.mums.auth.domain.permission.PermissionRepository;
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
public class PermissionServiceImpl implements PermissionService {

    private final PermissionRepository permissionRepository;
    private final PermissionAssembler permissionAssembler;

    @Override
    @Transactional(readOnly = true)
    public List<PermissionDTO> findTree() {
        List<Permission> permissions = permissionRepository.findAll().stream()
                .filter(permission -> Integer.valueOf(1).equals(permission.getStatus()))
                .toList();
        List<PermissionDTO> dtoList = permissionAssembler.toDTOList(permissions);

        return TreeUtils.buildTree(dtoList,
                PermissionDTO::getId,
                PermissionDTO::getParentId,
                PermissionDTO::setChildren,
                0L);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionDTO> findAll() {
        List<Permission> permissions = permissionRepository.findAll().stream()
                .filter(permission -> Integer.valueOf(1).equals(permission.getStatus()))
                .toList();
        return permissionAssembler.toDTOList(permissions);
    }

    @Override
    @Transactional(readOnly = true)
    public PermissionDTO findById(Long id) {
        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.PERMISSION_NOT_FOUND));
        return permissionAssembler.toDTO(permission);
    }

    @Override
    public PermissionDTO create(PermissionCreateCommand cmd) {
        // Check duplicate code
        if (permissionRepository.existsByPermissionCode(cmd.getPermissionCode())) {
            throw new BusinessException(ResultCode.PERMISSION_CODE_DUPLICATE);
        }

        Permission permission = permissionAssembler.toDomain(cmd);
        permission.setStatus(1);
        permission = permissionRepository.save(permission);
        return permissionAssembler.toDTO(permission);
    }

    @Override
    public PermissionDTO update(PermissionUpdateCommand cmd) {
        Permission existing = permissionRepository.findById(cmd.getId())
                .orElseThrow(() -> new BusinessException(ResultCode.PERMISSION_NOT_FOUND));

        // Update only non-null fields
        if (cmd.getPermissionName() != null) {
            existing.setPermissionName(cmd.getPermissionName());
        }
        if (cmd.getPath() != null) {
            existing.setPath(cmd.getPath());
        }
        if (cmd.getComponent() != null) {
            existing.setComponent(cmd.getComponent());
        }
        if (cmd.getIcon() != null) {
            existing.setIcon(cmd.getIcon());
        }
        if (cmd.getStatus() != null) {
            existing.setStatus(cmd.getStatus());
        }
        if (cmd.getSortOrder() != null) {
            existing.setSortOrder(cmd.getSortOrder());
        }

        permissionRepository.updateById(existing);
        return permissionAssembler.toDTO(existing);
    }

    @Override
    public void delete(Long id) {
        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.PERMISSION_NOT_FOUND));

        // Check if has children
        List<Permission> allPermissions = permissionRepository.findAll();
        boolean hasChildren = allPermissions.stream()
                .anyMatch(p -> id.equals(p.getParentId()));
        if (hasChildren) {
            throw new BusinessException(ResultCode.PERMISSION_HAS_CHILDREN);
        }

        // Delete permission (cascade will handle role-permission associations)
        permissionRepository.deleteById(id);
    }
}
