package com.base.mums.auth.adapter.controller;

import com.base.mums.auth.app.dto.LoginCommand;
import com.base.mums.auth.app.dto.LoginResultDTO;
import com.base.mums.auth.app.dto.TokenRefreshCommand;
import com.base.mums.auth.app.dto.UserDTO;
import com.base.mums.auth.app.dto.UserUpdateCommand;
import com.base.mums.auth.app.service.AuthService;
import com.base.mums.auth.app.service.UserService;
import com.base.mums.auth.adapter.dto.LoginRequest;
import com.base.mums.auth.adapter.dto.LoginResponse;
import com.base.mums.auth.adapter.dto.ProfileUpdateRequest;
import com.base.mums.auth.adapter.dto.TokenRefreshRequest;
import com.base.mums.auth.adapter.dto.WechatLoginRequest;
import com.base.mums.auth.adapter.integration.WechatSessionClient;
import com.base.mums.common.core.constant.GlobalConstants;
import com.base.mums.common.core.result.Result;
import com.base.mums.common.security.context.UserContextHolder;
import com.base.mums.common.security.jwt.JwtTokenProvider;
import com.base.mums.common.security.model.LoginUser;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
@Slf4j
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;
    private final WechatSessionClient wechatSessionClient;

    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody @Valid LoginRequest request) {
        LoginCommand command = new LoginCommand();
        command.setUsername(request.getUsername());
        command.setPassword(request.getPassword());

        return Result.ok(toLoginResponse(authService.login(command)));
    }

    @PostMapping("/wechat/login")
    public Result<LoginResponse> wechatLogin(@RequestBody @Valid WechatLoginRequest request) {
        String openId = wechatSessionClient.exchangeCode(request.getCode());
        return Result.ok(toLoginResponse(authService.wechatLogin(openId)));
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String authHeader = request.getHeader(GlobalConstants.TOKEN_HEADER);
        if (authHeader != null && authHeader.startsWith(GlobalConstants.TOKEN_PREFIX)) {
            String token = authHeader.substring(GlobalConstants.TOKEN_PREFIX.length()).trim();
            authService.logout(token);
        }
        return Result.ok();
    }

    @PostMapping("/refresh")
    public Result<LoginResponse> refresh(@RequestBody @Valid TokenRefreshRequest request) {
        TokenRefreshCommand command = new TokenRefreshCommand();
        command.setRefreshToken(request.getRefreshToken());

        return Result.ok(toLoginResponse(authService.refreshToken(command)));
    }

    private LoginResponse toLoginResponse(LoginResultDTO result) {
        UserDTO userInfo = result.getUserInfo();
        return LoginResponse.builder()
                .accessToken(result.getAccessToken())
                .refreshToken(result.getRefreshToken())
                .expiresIn(result.getExpiresIn())
                .userInfo(LoginResponse.UserInfo.builder()
                        .id(userInfo.getId())
                        .username(userInfo.getUsername())
                        .nickname(userInfo.getNickname())
                        .avatar(userInfo.getAvatar())
                        .roles(userInfo.getRoleCodes())
                        .build())
                .build();
    }

    @GetMapping("/me")
    public Result<UserDTO> me() {
        LoginUser loginUser = UserContextHolder.getCurrentUser();
        UserDTO userDTO = userService.findById(loginUser.getUserId());
        return Result.ok(userDTO);
    }

    @PutMapping("/profile")
    public Result<UserDTO> updateProfile(@RequestBody @Valid ProfileUpdateRequest request) {
        LoginUser loginUser = UserContextHolder.getCurrentUser();
        UserUpdateCommand command = new UserUpdateCommand();
        command.setId(loginUser.getUserId());
        command.setNickname(request.getNickname());
        command.setAvatar(request.getAvatar());
        return Result.ok(userService.update(command));
    }

    @GetMapping("/permissions")
    public Result<List<String>> permissions() {
        LoginUser loginUser = UserContextHolder.getCurrentUser();
        return Result.ok(loginUser.getPermissions() == null ? List.of() : loginUser.getPermissions());
    }
}
