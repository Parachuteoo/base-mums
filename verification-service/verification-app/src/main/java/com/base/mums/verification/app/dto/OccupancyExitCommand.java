package com.base.mums.verification.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OccupancyExitCommand {
    @NotNull(message = "展览ID不能为空")
    private Long exhibitionId;
    private String venue = "Default";
    @NotBlank(message = "设备编号不能为空")
    private String deviceId;
}
