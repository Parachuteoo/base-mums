package com.base.mums.auth.app.service;

import com.base.mums.auth.app.dto.LoginCommand;
import com.base.mums.auth.app.dto.LoginResultDTO;
import com.base.mums.auth.app.dto.TokenRefreshCommand;

public interface AuthService {

    LoginResultDTO login(LoginCommand cmd);

    void logout(String token);

    LoginResultDTO refreshToken(TokenRefreshCommand cmd);
}
