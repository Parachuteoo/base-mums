package com.base.mums.verification.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ForceVerifyCommand {
    @NotBlank(message = "票号不能为空")
    private String ticketNo;
    @NotBlank(message = "强制核销原因不能为空")
    private String reason;
    @NotBlank(message = "设备编号不能为空")
    private String deviceId;
    @NotNull(message = "展览ID不能为空")
    private Long exhibitionId;
}
