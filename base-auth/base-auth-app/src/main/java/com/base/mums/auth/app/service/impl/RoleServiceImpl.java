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
import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.common.core.result.ResultCode;
import com.base.mums.common.core.util.TreeUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class RoleServiceImpl implements RoleService {

    private static final String SUPER_ADMIN = "SUPER_ADMIN";
    private static final String ADMIN = "ADMIN";
    private static final Set<String> BACKOFFICE_ROLE_CODES = Set.of(SUPER_ADMIN, ADMIN);
    private static final List<String> GOVERNANCE_PERMISSION_PREFIXES = List.of("role:", "permission:");

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RoleAssembler roleAssembler;
    private final PermissionAssembler permissionAssembler;

    @Override
    @Transactional(readOnly = true)
    public PageResult<RoleDTO> findPage(RolePageQuery q) {
        int pageNum = q.getPageNum() != null ? q.getPageNum() : 1;
        int pageSize = q.getPageSize() != null ? q.getPageSize() : 10;

        String keyword = q.getKeyword() == null ? "" : q.getKeyword().trim().toLowerCase();
        List<Role> matching = roleRepository.findAll().stream()
                .filter(this::isBackofficeRole)
                .filter(role -> keyword.isEmpty()
                        || role.getRoleCode().toLowerCase().contains(keyword)
                        || (role.getRoleName() != null && role.getRoleName().toLowerCase().contains(keyword)))
                .sorted(Comparator.comparing(role -> SUPER_ADMIN.equals(role.getRoleCode()) ? 0 : 1))
                .toList();
        int from = Math.min((pageNum - 1) * pageSize, matching.size());
        int to = Math.min(from + pageSize, matching.size());
        List<RoleDTO> dtoList = roleAssembler.toDTOList(matching.subList(from, to));

        return PageResult.of((long) matching.size(), (long) pageNum, (long) pageSize, dtoList);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleDTO> findAll() {
        List<Role> roles = roleRepository.findAll().stream()
                .filter(this::isBackofficeRole)
                .sorted(Comparator.comparing(role -> SUPER_ADMIN.equals(role.getRoleCode()) ? 0 : 1))
                .toList();
        return roleAssembler.toDTOList(roles);
    }

    @Override
    @Transactional(readOnly = true)
    public RoleDTO findById(Long id) {
        Role role = requireBackofficeRole(id);
        return roleAssembler.toDTO(role);
    }

    @Override
    public RoleDTO create(RoleCreateCommand cmd) {
        throw new BusinessException(ResultCode.BAD_REQUEST, "后台岗位固定为超级管理员和管理员，不允许新增角色");
    }

    @Override
    public RoleDTO update(RoleUpdateCommand cmd) {
        requireBackofficeRole(cmd.getId());
        throw new BusinessException(ResultCode.BAD_REQUEST, "固定后台岗位的名称、状态和排序不可修改");
    }

    @Override
    public void delete(Long id) {
        requireBackofficeRole(id);
        throw new BusinessException(ResultCode.BAD_REQUEST, "固定后台岗位不可删除");
    }

    @Override
    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        Role role = requireBackofficeRole(roleId);
        if (SUPER_ADMIN.equals(role.getRoleCode())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "超级管理员权限由系统保护，不允许重新分配");
        }
        if (!ADMIN.equals(role.getRoleCode())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "只能为管理员岗位分配权限");
        }

        Set<Long> normalizedIds = permissionIds == null
                ? Set.of()
                : new LinkedHashSet<>(permissionIds);
        for (Long permissionId : normalizedIds) {
            Permission permission = permissionRepository.findById(permissionId)
                    .orElseThrow(() -> new BusinessException(ResultCode.BAD_REQUEST, "所选权限不存在"));
            if (!Integer.valueOf(1).equals(permission.getStatus())) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "不能分配已停用权限");
            }
            if (isGovernancePermission(permission)) {
                throw new BusinessException(ResultCode.FORBIDDEN, "管理员不能获得角色或权限治理能力");
            }
        }

        // 先完整校验，再替换授权，避免非法请求导致原权限丢失。
        roleRepository.removeRolePermissions(roleId);
        for (Long permissionId : normalizedIds) {
            roleRepository.addRolePermission(roleId, permissionId);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionDTO> getRolePermissions(Long roleId) {
        Role role = requireBackofficeRole(roleId);
        List<Permission> permissions = permissionRepository.findByRoleId(roleId).stream()
                .filter(permission -> SUPER_ADMIN.equals(role.getRoleCode()) || !isGovernancePermission(permission))
                .toList();
        List<PermissionDTO> dtoList = permissionAssembler.toDTOList(permissions);

        // Build tree
        return TreeUtils.buildTree(dtoList,
                PermissionDTO::getId,
                PermissionDTO::getParentId,
                PermissionDTO::setChildren,
                0L);
    }

    private boolean isBackofficeRole(Role role) {
        return role != null && BACKOFFICE_ROLE_CODES.contains(role.getRoleCode());
    }

    private boolean isGovernancePermission(Permission permission) {
        String code = permission == null ? null : permission.getPermissionCode();
        return code != null && GOVERNANCE_PERMISSION_PREFIXES.stream().anyMatch(code::startsWith);
    }

    private Role requireBackofficeRole(Long roleId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new BusinessException(ResultCode.ROLE_NOT_FOUND));
        if (!isBackofficeRole(role)) {
            throw new BusinessException(ResultCode.ROLE_NOT_FOUND);
        }
        return role;
    }
}
