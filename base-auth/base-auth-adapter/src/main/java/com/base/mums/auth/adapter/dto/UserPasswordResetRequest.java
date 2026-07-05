package com.base.mums.auth.adapter.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserPasswordResetRequest {

    @NotBlank
    private String newPassword;
}
