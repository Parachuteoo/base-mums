package com.base.mums.auth.app.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResultDTO {

    private String accessToken;
    private String refreshToken;
    private Long expiresIn;
    private UserDTO userInfo;
}
