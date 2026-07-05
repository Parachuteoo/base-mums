package com.base.mums.verification.app.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ForceVerifyCommand {
    @NotBlank(message = "票号不能为空")
    private String ticketNo;
    private String reason;
    private String deviceId;
    private Long operatorId;
}
