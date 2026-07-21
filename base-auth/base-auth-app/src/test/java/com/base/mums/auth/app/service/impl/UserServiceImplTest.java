package com.base.mums.auth.app.service.impl;

import com.base.mums.auth.app.assembler.RoleAssembler;
import com.base.mums.auth.app.assembler.UserAssembler;
import com.base.mums.auth.app.dto.UserCreateCommand;
import com.base.mums.auth.app.dto.UserDTO;
import com.base.mums.auth.app.dto.UserPageQuery;
import com.base.mums.auth.app.dto.UserUpdateCommand;
import com.base.mums.auth.domain.gateway.AuthGateway;
import com.base.mums.auth.domain.role.Role;
import com.base.mums.auth.domain.role.RoleRepository;
import com.base.mums.auth.domain.user.User;
import com.base.mums.auth.domain.user.UserRepository;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService 用户服务")
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private UserAssembler userAssembler;
    @Mock
    private RoleAssembler roleAssembler;
    @Mock
    private AuthGateway authGateway;

    @InjectMocks
    private UserServiceImpl userService;

    @Nested
    @DisplayName("create")
    class CreateTests {

        @Test
        @DisplayName("用户名已存在 → 抛出 DUPLICATE_USERNAME")
        void duplicateUsername() {
            UserCreateCommand cmd = new UserCreateCommand();
            cmd.setUsername("admin");

            when(userRepository.existsByUsername("admin")).thenReturn(true);

            assertThatThrownBy(() -> userService.create(cmd))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(ResultCode.DUPLICATE_USERNAME.getCode());
        }

        @Test
        @DisplayName("创建成功 → 密码加密存储，默认启用")
        void createSuccess() {
            UserCreateCommand cmd = new UserCreateCommand();
            cmd.setUsername("newuser");
            cmd.setPassword("123456");

            User domainUser = User.builder().username("newuser").build();
            User savedUser = User.builder().id(10L).username("newuser").status(1).build();
            UserDTO dto = UserDTO.builder().build();

            when(userRepository.existsByUsername("newuser")).thenReturn(false);
            when(userAssembler.toDomain(cmd)).thenReturn(domainUser);
            when(authGateway.encryptPassword("123456")).thenReturn("encrypted_pwd");
            when(userRepository.save(any(User.class))).thenReturn(savedUser);
            when(userAssembler.toDTO(savedUser)).thenReturn(dto);

            UserDTO result = userService.create(cmd);

            assertThat(result).isNotNull();

            // 验证密码被加密
            verify(authGateway).encryptPassword("123456");
            // 验证状态设为启用
            assertThat(domainUser.getStatus()).isEqualTo(1);
            assertThat(domainUser.getPassword()).isEqualTo("encrypted_pwd");
        }
    }

    @Nested
    @DisplayName("update")
    class UpdateTests {

        @Test
        @DisplayName("更新头像 → 保存 OSS 地址")
        void updateAvatar() {
            User user = User.builder().id(1L).username("visitor").build();
            UserUpdateCommand cmd = new UserUpdateCommand();
            cmd.setId(1L);
            cmd.setNickname("新昵称");
            cmd.setAvatar("https://example.oss-cn-shenzhen.aliyuncs.com/avatar.png");

            when(userRepository.findById(1L)).thenReturn(Optional.of(user));
            when(userAssembler.toDTO(user)).thenReturn(UserDTO.builder().avatar(cmd.getAvatar()).build());

            UserDTO result = userService.update(cmd);

            assertThat(user.getAvatar()).isEqualTo(cmd.getAvatar());
            assertThat(user.getNickname()).isEqualTo(cmd.getNickname());
            assertThat(result.getAvatar()).isEqualTo(cmd.getAvatar());
            verify(userRepository).updateById(user);
        }
    }

    @Nested
    @DisplayName("delete")
    class DeleteTests {

        @Test
        @DisplayName("用户不存在 → 抛出 USER_NOT_FOUND")
        void userNotFound() {
            when(userRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.delete(999L))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(ResultCode.USER_NOT_FOUND.getCode());
        }

        @Test
        @DisplayName("删除成功 → 软删除（status=0），不物理删除")
        void softDelete() {
            User user = User.builder().id(1L).username("admin").status(1).build();
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));

            userService.delete(1L);

            assertThat(user.getStatus()).isEqualTo(0);
            verify(userRepository).updateById(user);
            // 软删除，不应调用 deleteById
            verify(userRepository, never()).deleteById(any());
        }
    }

    @Nested
    @DisplayName("resetPassword")
    class ResetPasswordTests {

        @Test
        @DisplayName("用户不存在 → 抛出 USER_NOT_FOUND")
        void userNotFound() {
            when(userRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.resetPassword(999L, "newpwd"))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(ResultCode.USER_NOT_FOUND.getCode());
        }

        @Test
        @DisplayName("重置成功 → 密码加密更新")
        void success() {
            User user = User.builder().id(1L).username("admin").password("old_pwd").build();
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));
            when(authGateway.encryptPassword("new_password")).thenReturn("encrypted_new");

            userService.resetPassword(1L, "new_password");

            assertThat(user.getPassword()).isEqualTo("encrypted_new");
            verify(userRepository).updateById(user);
        }
    }

    @Nested
    @DisplayName("assignRoles")
    class AssignRolesTests {

        @Test
        @DisplayName("超级管理员账号受保护 → 不允许重新分配岗位")
        void protectedSuperAdmin() {
            User user = User.builder().id(1L).username("admin").build();
            Role superAdmin = Role.builder().id(10L).roleCode("SUPER_ADMIN").build();
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));
            when(roleRepository.findByUserId(1L)).thenReturn(List.of(superAdmin));

            assertThatThrownBy(() -> userService.assignRoles(1L, List.of()))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(ResultCode.FORBIDDEN.getCode());
            verify(userRepository, never()).removeUserRoles(1L);
        }

        @Test
        @DisplayName("授予管理员岗位 → 保留原有观众身份")
        void preservesVisitorIdentity() {
            User user = User.builder().id(2L).username("visitor").build();
            Role visitor = Role.builder().id(20L).roleCode("VISITOR").build();
            Role admin = Role.builder().id(30L).roleCode("ADMIN").build();
            when(userRepository.findById(2L)).thenReturn(Optional.of(user));
            when(roleRepository.findByUserId(2L)).thenReturn(List.of(visitor));
            when(roleRepository.findById(30L)).thenReturn(Optional.of(admin));

            userService.assignRoles(2L, List.of(30L));

            verify(userRepository).removeUserRoles(2L);
            verify(userRepository).addUserRole(2L, 20L);
            verify(userRepository).addUserRole(2L, 30L);
        }
    }
}
