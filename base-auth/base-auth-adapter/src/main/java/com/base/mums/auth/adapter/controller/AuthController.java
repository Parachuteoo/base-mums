package com.base.mums.auth.adapter.controller;

import com.base.mums.auth.app.dto.LoginCommand;
import com.base.mums.auth.app.dto.LoginResultDTO;
import com.base.mums.auth.app.dto.TokenRefreshCommand;
import com.base.mums.auth.app.dto.UserDTO;
import com.base.mums.auth.app.service.AuthService;
import com.base.mums.auth.app.service.UserService;
import com.base.mums.auth.adapter.dto.LoginRequest;
import com.base.mums.auth.adapter.dto.LoginResponse;
import com.base.mums.auth.adapter.dto.TokenRefreshRequest;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
@Slf4j
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody @Valid LoginRequest request) {
        LoginCommand command = new LoginCommand();
        command.setUsername(request.getUsername());
        command.setPassword(request.getPassword());

        LoginResultDTO result = authService.login(command);

        UserDTO userInfo = result.getUserInfo();
        LoginResponse response = LoginResponse.builder()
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

        return Result.ok(response);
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

        LoginResultDTO result = authService.refreshToken(command);

        UserDTO userInfo = result.getUserInfo();
        LoginResponse response = LoginResponse.builder()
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

        return Result.ok(response);
    }

    @GetMapping("/me")
    public Result<UserDTO> me() {
        LoginUser loginUser = UserContextHolder.getCurrentUser();
        UserDTO userDTO = userService.findById(loginUser.getUserId());
        return Result.ok(userDTO);
    }
}
