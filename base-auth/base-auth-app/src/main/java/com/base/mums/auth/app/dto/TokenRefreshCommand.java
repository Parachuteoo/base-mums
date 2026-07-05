package com.base.mums.auth.app.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TokenRefreshCommand {

    @NotBlank(message = "刷新令牌不能为空")
    private String refreshToken;
}
