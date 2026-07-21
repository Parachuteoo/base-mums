package com.base.mums.member.app.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CouponFlashSaleCreateCommand {

    @NotNull
    private Long templateId;
    @NotBlank
    private String activityName;
    @NotNull
    private LocalDateTime startTime;
    @NotNull
    private LocalDateTime endTime;
    @Min(1)
    private int totalStock;
    @Min(1)
    @Max(1)
    private int perUserLimit = 1;
    @Min(0)
    @Max(1)
    private Integer status = 0;
}
