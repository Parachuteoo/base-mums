package com.base.mums.auth.app.service.impl;

import com.base.mums.auth.app.assembler.UserAssembler;
import com.base.mums.auth.app.dto.LoginCommand;
import com.base.mums.auth.app.dto.LoginResultDTO;
import com.base.mums.auth.app.dto.TokenRefreshCommand;
import com.base.mums.auth.app.dto.UserDTO;
import com.base.mums.auth.domain.gateway.AuthGateway;
import com.base.mums.auth.domain.permission.Permission;
import com.base.mums.auth.domain.permission.PermissionRepository;
import com.base.mums.auth.domain.role.Role;
import com.base.mums.auth.domain.role.RoleRepository;
import com.base.mums.auth.domain.user.User;
import com.base.mums.auth.domain.user.UserRepository;
import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.common.core.result.ResultCode;
import com.base.mums.common.security.constant.SecurityConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("AuthService 认证服务")
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PermissionRepository permissionRepository;
    @Mock
    private AuthGateway authGateway;
    @Mock
    private UserAssembler userAssembler;
    @Mock
    private StringRedisTemplate stringRedisTemplate;
    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private AuthServiceImpl authService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("admin")
                .password("encoded_password")
                .status(1)
                .build();

        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Nested
    @DisplayName("wechatLogin 微信小程序登录")
    class WechatLoginTests {

        @Test
        @DisplayName("首次登录 → 创建观众账号、绑定 VISITOR 角色并签发双 Token")
        void firstLoginCreatesVisitorAndIssuesTokens() {
            Role visitorRole = Role.builder()
                    .id(20L)
                    .roleCode("VISITOR")
                    .roleName("观众")
                    .status(1)
                    .build();

            when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());
            when(authGateway.encryptPassword(anyString())).thenReturn("encoded_random_password");
            when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
                User user = invocation.getArgument(0);
                user.setId(2L);
                return user;
            });
            when(roleRepository.findByRoleCode("VISITOR")).thenReturn(Optional.of(visitorRole));
            when(roleRepository.findByUserId(2L))
                    .thenReturn(List.of(), List.of(visitorRole));
            when(permissionRepository.findByRoleId(20L)).thenReturn(List.of());
            when(authGateway.generateAccessToken(eq(2L), startsWith("wx_"), eq(List.of("VISITOR"))))
                    .thenReturn("wechat_access_token");
            when(authGateway.generateRefreshToken(2L)).thenReturn("wechat_refresh_token");
            when(authGateway.getTokenRemainingTime("wechat_access_token")).thenReturn(7200000L);
            when(userAssembler.toDTO(any(User.class))).thenReturn(UserDTO.builder()
                    .id(2L)
                    .username("wx_visitor")
                    .nickname("微信观众")
                    .build());

            LoginResultDTO result = authService.wechatLogin("stable-open-id");

            assertThat(result.getAccessToken()).isEqualTo("wechat_access_token");
            assertThat(result.getRefreshToken()).isEqualTo("wechat_refresh_token");
            assertThat(result.getUserInfo().getRoleCodes()).containsExactly("VISITOR");
            verify(userRepository).findByUsername(startsWith("wx_"));
            verify(userRepository).addUserRole(2L, 20L);
        }
    }

    @Nested
    @DisplayName("login 登录")
    class LoginTests {

        @Test
        @DisplayName("成功登录 → 返回 accessToken + refreshToken + userInfo")
        void loginSuccess() {
            LoginCommand cmd = new LoginCommand();
            cmd.setUsername("admin");
            cmd.setPassword("password123");

            when(userRepository.findByUsername("admin")).thenReturn(Optional.of(testUser));
            when(valueOperations.get(SecurityConstants.LOGIN_RETRY_PREFIX + "admin")).thenReturn(null);
            when(authGateway.matchesPassword("password123", "encoded_password")).thenReturn(true);
            when(roleRepository.findByUserId(1L)).thenReturn(List.of(
                    Role.builder().id(10L).roleCode("ADMIN").build()
            ));
            when(permissionRepository.findByRoleId(10L)).thenReturn(List.of(
                    Permission.builder().permissionCode("sys:user:list").build()
            ));
            when(authGateway.generateAccessToken(1L, "admin", List.of("ADMIN"))).thenReturn("access_token_xxx");
            when(authGateway.generateRefreshToken(1L)).thenReturn("refresh_token_xxx");
            when(authGateway.getTokenRemainingTime("access_token_xxx")).thenReturn(7200000L);
            when(userAssembler.toDTO(testUser)).thenReturn(UserDTO.builder().build());

            LoginResultDTO result = authService.login(cmd);

            assertThat(result.getAccessToken()).isEqualTo("access_token_xxx");
            assertThat(result.getRefreshToken()).isEqualTo("refresh_token_xxx");
            assertThat(result.getExpiresIn()).isEqualTo(7200000L);
            assertThat(result.getUserInfo()).isNotNull();

            // 验证：缓存了角色和权限
            verify(authGateway).cacheUserRoles(eq(1L), eq(List.of("ADMIN")));
            verify(authGateway).cacheUserPermissions(eq(1L), eq(List.of("sys:user:list")));
            // 验证：成功登录后清理重试计数
            verify(stringRedisTemplate).delete(SecurityConstants.LOGIN_RETRY_PREFIX + "admin");
        }

        @Test
        @DisplayName("用户不存在 → 抛出 USER_NOT_FOUND")
        void userNotFound() {
            LoginCommand cmd = new LoginCommand();
            cmd.setUsername("ghost");
            cmd.setPassword("xxx");

            when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> authService.login(cmd))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(ResultCode.USER_NOT_FOUND.getCode());
        }

        @Test
        @DisplayName("账号已禁用 → 抛出 ACCOUNT_DISABLED")
        void accountDisabled() {
            testUser.setStatus(0);
            LoginCommand cmd = new LoginCommand();
            cmd.setUsername("admin");
            cmd.setPassword("xxx");

            when(userRepository.findByUsername("admin")).thenReturn(Optional.of(testUser));

            assertThatThrownBy(() -> authService.login(cmd))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(ResultCode.ACCOUNT_DISABLED.getCode());
        }

        @Test
        @DisplayName("账号 status=null → 抛出 ACCOUNT_DISABLED")
        void accountStatusNull() {
            testUser.setStatus(null);
            LoginCommand cmd = new LoginCommand();
            cmd.setUsername("admin");
            cmd.setPassword("xxx");

            when(userRepository.findByUsername("admin")).thenReturn(Optional.of(testUser));

            assertThatThrownBy(() -> authService.login(cmd))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(ResultCode.ACCOUNT_DISABLED.getCode());
        }

        @Test
        @DisplayName("重试次数超限 → 抛出 ACCOUNT_LOCKED")
        void accountLocked() {
            LoginCommand cmd = new LoginCommand();
            cmd.setUsername("admin");
            cmd.setPassword("xxx");

            when(userRepository.findByUsername("admin")).thenReturn(Optional.of(testUser));
            when(valueOperations.get(SecurityConstants.LOGIN_RETRY_PREFIX + "admin")).thenReturn("5");

            assertThatThrownBy(() -> authService.login(cmd))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(ResultCode.ACCOUNT_LOCKED.getCode());
        }

        @Test
        @DisplayName("密码错误 → 递增重试计数，抛出 BAD_CREDENTIALS")
        void badCredentialsIncrementsRetry() {
            LoginCommand cmd = new LoginCommand();
            cmd.setUsername("admin");
            cmd.setPassword("wrong_password");

            when(userRepository.findByUsername("admin")).thenReturn(Optional.of(testUser));
            when(valueOperations.get(SecurityConstants.LOGIN_RETRY_PREFIX + "admin")).thenReturn("2");
            when(authGateway.matchesPassword("wrong_password", "encoded_password")).thenReturn(false);
            when(valueOperations.increment(SecurityConstants.LOGIN_RETRY_PREFIX + "admin")).thenReturn(3L);

            assertThatThrownBy(() -> authService.login(cmd))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(ResultCode.BAD_CREDENTIALS.getCode());

            // 验证重试计数递增
            verify(valueOperations).increment(SecurityConstants.LOGIN_RETRY_PREFIX + "admin");
        }
    }

    @Nested
    @DisplayName("logout 登出")
    class LogoutTests {

        @Test
        @DisplayName("将 token 加入黑名单")
        void blacklistToken() {
            when(authGateway.getTokenRemainingTime("some_token")).thenReturn(3600L);

            authService.logout("some_token");

            verify(authGateway).blacklistToken("some_token", 3600L);
        }
    }

    @Nested
    @DisplayName("refreshToken 刷新令牌")
    class RefreshTokenTests {

        @Test
        @DisplayName("token在黑名单中 → 抛出 TOKEN_BLACKLISTED")
        void tokenBlacklisted() {
            TokenRefreshCommand cmd = new TokenRefreshCommand();
            cmd.setRefreshToken("blacklisted_token");

            when(authGateway.isTokenBlacklisted("blacklisted_token")).thenReturn(true);

            assertThatThrownBy(() -> authService.refreshToken(cmd))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(ResultCode.TOKEN_BLACKLISTED.getCode());
        }

        @Test
        @DisplayName("token类型不是REFRESH → 抛出 TOKEN_INVALID")
        void tokenTypeNotRefresh() {
            TokenRefreshCommand cmd = new TokenRefreshCommand();
            cmd.setRefreshToken("access_token");

            when(authGateway.isTokenBlacklisted("access_token")).thenReturn(false);
            when(authGateway.getTokenType("access_token")).thenReturn("ACCESS");

            assertThatThrownBy(() -> authService.refreshToken(cmd))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(ResultCode.TOKEN_INVALID.getCode());
        }

        @Test
        @DisplayName("用户不存在 → 抛出 USER_NOT_FOUND")
        void userNotFound() {
            TokenRefreshCommand cmd = new TokenRefreshCommand();
            cmd.setRefreshToken("valid_refresh");

            when(authGateway.isTokenBlacklisted("valid_refresh")).thenReturn(false);
            when(authGateway.getTokenType("valid_refresh")).thenReturn("REFRESH");
            when(authGateway.getUserIdFromToken("valid_refresh")).thenReturn(999L);
            when(userRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> authService.refreshToken(cmd))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(ResultCode.USER_NOT_FOUND.getCode());
        }
    }
}
