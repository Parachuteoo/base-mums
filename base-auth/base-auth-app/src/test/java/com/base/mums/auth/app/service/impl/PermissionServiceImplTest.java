package com.base.mums.auth.app.service.impl;

import com.base.mums.auth.app.assembler.PermissionAssembler;
import com.base.mums.auth.app.dto.PermissionCreateCommand;
import com.base.mums.auth.app.dto.PermissionDTO;
import com.base.mums.auth.domain.permission.Permission;
import com.base.mums.auth.domain.permission.PermissionRepository;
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
@DisplayName("PermissionService 权限服务")
class PermissionServiceImplTest {

    @Mock
    private PermissionRepository permissionRepository;
    @Mock
    private PermissionAssembler permissionAssembler;

    @InjectMocks
    private PermissionServiceImpl permissionService;

    @Nested
    @DisplayName("create")
    class CreateTests {

        @Test
        @DisplayName("权限编码已存在 → 抛出 PERMISSION_CODE_DUPLICATE")
        void duplicatePermissionCode() {
            PermissionCreateCommand cmd = new PermissionCreateCommand();
            cmd.setPermissionCode("sys:user:list");

            when(permissionRepository.existsByPermissionCode("sys:user:list")).thenReturn(true);

            assertThatThrownBy(() -> permissionService.create(cmd))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(ResultCode.PERMISSION_CODE_DUPLICATE.getCode());
        }
    }

    @Nested
    @DisplayName("delete")
    class DeleteTests {

        @Test
        @DisplayName("权限不存在 → 抛出 PERMISSION_NOT_FOUND")
        void permissionNotFound() {
            when(permissionRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> permissionService.delete(999L))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(ResultCode.PERMISSION_NOT_FOUND.getCode());
        }

        @Test
        @DisplayName("存在子权限 → 抛出 PERMISSION_HAS_CHILDREN")
        void permissionHasChildren() {
            Permission parent = Permission.builder().id(1L).permissionCode("sys:user").build();
            Permission child = Permission.builder().id(2L).parentId(1L).permissionCode("sys:user:list").build();

            when(permissionRepository.findById(1L)).thenReturn(Optional.of(parent));
            when(permissionRepository.findAll()).thenReturn(List.of(parent, child));

            assertThatThrownBy(() -> permissionService.delete(1L))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(ResultCode.PERMISSION_HAS_CHILDREN.getCode());

            // 验证没有执行删除
            verify(permissionRepository, never()).deleteById(any());
        }

        @Test
        @DisplayName("删除成功 → 无子节点时删除")
        void deleteSuccess() {
            Permission leaf = Permission.builder().id(2L).parentId(1L).permissionCode("sys:user:list").build();

            when(permissionRepository.findById(2L)).thenReturn(Optional.of(leaf));
            when(permissionRepository.findAll()).thenReturn(List.of(leaf));

            permissionService.delete(2L);

            verify(permissionRepository).deleteById(2L);
        }
    }
}
