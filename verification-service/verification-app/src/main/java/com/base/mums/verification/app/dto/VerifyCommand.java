package com.base.mums.verification.app.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VerifyCommand {
    @NotBlank(message = "二维码内容不能为空")
    private String qrPayload;
    private String deviceId;
    private Long operatorId;
}
