package com.base.mums.auth.app.service.impl;

import com.base.mums.auth.app.assembler.RoleAssembler;
import com.base.mums.auth.app.assembler.UserAssembler;
import com.base.mums.auth.app.dto.PageResult;
import com.base.mums.auth.app.dto.RoleDTO;
import com.base.mums.auth.app.dto.UserCreateCommand;
import com.base.mums.auth.app.dto.UserDTO;
import com.base.mums.auth.app.dto.UserPageQuery;
import com.base.mums.auth.app.dto.UserUpdateCommand;
import com.base.mums.auth.app.service.UserService;
import com.base.mums.auth.domain.gateway.AuthGateway;
import com.base.mums.auth.domain.role.Role;
import com.base.mums.auth.domain.role.RoleRepository;
import com.base.mums.auth.domain.user.User;
import com.base.mums.auth.domain.user.UserRepository;
import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.common.core.result.ResultCode;
import com.base.mums.common.core.util.Assert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserAssembler userAssembler;
    private final RoleAssembler roleAssembler;
    private final AuthGateway authGateway;

    @Override
    @Transactional(readOnly = true)
    public PageResult<UserDTO> findPage(UserPageQuery q) {
        int pageNum = q.getPageNum() != null ? q.getPageNum() : 1;
        int pageSize = q.getPageSize() != null ? q.getPageSize() : 10;

        long total = userRepository.count(q.getKeyword(), q.getStatus());
        List<User> users = userRepository.findList(q.getKeyword(), q.getStatus(), (long) pageNum, (long) pageSize);
        List<UserDTO> userDTOs = userAssembler.toDTOList(users);

        // Populate role codes for each user
        for (int i = 0; i < users.size(); i++) {
            List<Role> roles = roleRepository.findByUserId(users.get(i).getId());
            List<String> roleCodes = roles.stream()
                    .map(Role::getRoleCode)
                    .collect(Collectors.toList());
            userDTOs.get(i).setRoleCodes(roleCodes);
        }

        return PageResult.of(total, (long) pageNum, (long) pageSize, userDTOs);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.USER_NOT_FOUND));
        UserDTO dto = userAssembler.toDTO(user);

        // Populate role codes
        List<Role> roles = roleRepository.findByUserId(user.getId());
        List<String> roleCodes = roles.stream()
                .map(Role::getRoleCode)
                .collect(Collectors.toList());
        dto.setRoleCodes(roleCodes);

        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> findByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return userAssembler.toDTOList(userRepository.findByIds(ids.stream().distinct().toList()));
    }

    @Override
    public UserDTO create(UserCreateCommand cmd) {
        // Check duplicate username
        if (userRepository.existsByUsername(cmd.getUsername())) {
            throw new BusinessException(ResultCode.DUPLICATE_USERNAME);
        }

        User user = userAssembler.toDomain(cmd);
        user.setPassword(authGateway.encryptPassword(cmd.getPassword()));
        user.setStatus(1);
        user = userRepository.save(user);
        return userAssembler.toDTO(user);
    }

    @Override
    public UserDTO update(UserUpdateCommand cmd) {
        User existing = userRepository.findById(cmd.getId())
                .orElseThrow(() -> new BusinessException(ResultCode.USER_NOT_FOUND));
        rejectProtectedSuperAdmin(existing.getId());

        // Update only non-null fields
        if (cmd.getNickname() != null) {
            existing.setNickname(cmd.getNickname());
        }
        if (cmd.getEmail() != null) {
            existing.setEmail(cmd.getEmail());
        }
        if (cmd.getPhone() != null) {
            existing.setPhone(cmd.getPhone());
        }
        if (cmd.getAvatar() != null) {
            existing.setAvatar(cmd.getAvatar());
        }
        if (cmd.getStatus() != null) {
            existing.setStatus(cmd.getStatus());
        }

        userRepository.updateById(existing);
        return userAssembler.toDTO(existing);
    }

    @Override
    public void delete(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.USER_NOT_FOUND));
        rejectProtectedSuperAdmin(user.getId());
        user.setStatus(0);
        userRepository.updateById(user);
    }

    @Override
    public void assignRoles(Long userId, List<Long> roleIds) {
        if (userRepository.findById(userId).isEmpty()) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        List<Role> existingRoles = roleRepository.findByUserId(userId);
        if (existingRoles.stream().anyMatch(role -> "SUPER_ADMIN".equals(role.getRoleCode()))) {
            throw new BusinessException(ResultCode.FORBIDDEN, "超级管理员账号受系统保护，不允许变更岗位");
        }

        List<Role> requestedRoles = new ArrayList<>();
        if (roleIds != null) {
            for (Long roleId : roleIds.stream().distinct().toList()) {
                Role role = roleRepository.findById(roleId)
                        .orElseThrow(() -> new BusinessException(ResultCode.ROLE_NOT_FOUND));
                if (!"ADMIN".equals(role.getRoleCode())) {
                    throw new BusinessException(ResultCode.BAD_REQUEST, "后台仅允许授予普通管理员岗位");
                }
                requestedRoles.add(role);
            }
        }

        List<Role> visitorRoles = existingRoles.stream()
                .filter(role -> "VISITOR".equals(role.getRoleCode()))
                .toList();

        userRepository.removeUserRoles(userId);
        for (Role visitorRole : visitorRoles) {
            userRepository.addUserRole(userId, visitorRole.getId());
        }
        for (Role requestedRole : requestedRoles) {
            userRepository.addUserRole(userId, requestedRole.getId());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleDTO> getUserRoles(Long userId) {
        List<Role> roles = roleRepository.findByUserId(userId);
        return roleAssembler.toDTOList(roles);
    }

    @Override
    public void resetPassword(Long userId, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ResultCode.USER_NOT_FOUND));
        rejectProtectedSuperAdmin(user.getId());
        user.setPassword(authGateway.encryptPassword(newPassword));
        userRepository.updateById(user);
    }

    private void rejectProtectedSuperAdmin(Long userId) {
        boolean protectedAccount = roleRepository.findByUserId(userId).stream()
                .anyMatch(role -> "SUPER_ADMIN".equals(role.getRoleCode()));
        if (protectedAccount) {
            throw new BusinessException(ResultCode.FORBIDDEN, "超级管理员账号受系统保护，不允许修改");
        }
    }
}
