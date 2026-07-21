package com.base.mums.auth.app.service.impl;

import com.base.mums.auth.app.assembler.PermissionAssembler;
import com.base.mums.auth.app.assembler.RoleAssembler;
import com.base.mums.auth.app.dto.RoleCreateCommand;
import com.base.mums.auth.app.dto.RoleDTO;
import com.base.mums.auth.app.dto.RoleUpdateCommand;
import com.base.mums.auth.domain.permission.PermissionRepository;
import com.base.mums.auth.domain.permission.Permission;
import com.base.mums.auth.domain.role.Role;
import com.base.mums.auth.domain.role.RoleRepository;
import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.common.core.result.ResultCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RoleService 角色服务")
class RoleServiceImplTest {

    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PermissionRepository permissionRepository;
    @Mock
    private RoleAssembler roleAssembler;
    @Mock
    private PermissionAssembler permissionAssembler;

    @InjectMocks
    private RoleServiceImpl roleService;

    @Nested
    @DisplayName("assignPermissions")
    class AssignPermissionsTests {

        @Test
        @DisplayName("普通管理员不能获得角色治理权限")
        void adminCannotReceiveGovernancePermission() {
            Role role = Role.builder().id(2L).roleCode("ADMIN").build();
            Permission permission = Permission.builder()
                    .id(20L).permissionCode("role:list").status(1).build();
            when(roleRepository.findById(2L)).thenReturn(Optional.of(role));
            when(permissionRepository.findById(20L)).thenReturn(Optional.of(permission));

            assertThatThrownBy(() -> roleService.assignPermissions(2L, List.of(20L)))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(ResultCode.FORBIDDEN.getCode());

            verify(roleRepository, never()).removeRolePermissions(any());
        }

        @Test
        @DisplayName("超级管理员权限不能重新分配")
        void superAdminPermissionsAreImmutable() {
            Role role = Role.builder().id(1L).roleCode("SUPER_ADMIN").build();
            when(roleRepository.findById(1L)).thenReturn(Optional.of(role));

            assertThatThrownBy(() -> roleService.assignPermissions(1L, List.of()))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(ResultCode.FORBIDDEN.getCode());

            verify(roleRepository, never()).removeRolePermissions(any());
        }
    }

    @Nested
    @DisplayName("create")
    class CreateTests {

        @Test
        @DisplayName("固定双角色模型 → 拒绝创建任意新角色")
        void fixedRoleModelRejectsCreation() {
            RoleCreateCommand cmd = new RoleCreateCommand();
            cmd.setRoleCode("EDITOR");

            assertThatThrownBy(() -> roleService.create(cmd))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(ResultCode.BAD_REQUEST.getCode());
        }
    }

    @Nested
    @DisplayName("delete")
    class DeleteTests {

        @Test
        @DisplayName("角色不存在 → 抛出 ROLE_NOT_FOUND")
        void roleNotFound() {
            when(roleRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> roleService.delete(999L))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(ResultCode.ROLE_NOT_FOUND.getCode());
        }

        @Test
        @DisplayName("固定后台岗位 → 禁止删除")
        void fixedRoleIsProtected() {
            Role role = Role.builder().id(1L).roleCode("ADMIN").build();
            when(roleRepository.findById(1L)).thenReturn(Optional.of(role));

            assertThatThrownBy(() -> roleService.delete(1L))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(ResultCode.BAD_REQUEST.getCode());

            verify(roleRepository, never()).deleteById(any());
        }

        @Test
        @DisplayName("观众身份不是后台岗位 → 后台角色接口视为不存在")
        void visitorIsNotBackofficeRole() {
            Role role = Role.builder().id(1L).roleCode("VISITOR").build();
            when(roleRepository.findById(1L)).thenReturn(Optional.of(role));

            assertThatThrownBy(() -> roleService.delete(1L))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(ResultCode.ROLE_NOT_FOUND.getCode());
        }
    }
}
