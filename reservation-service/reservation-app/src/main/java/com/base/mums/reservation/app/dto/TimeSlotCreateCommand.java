package com.base.mums.reservation.app.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class TimeSlotCreateCommand {

    @NotNull(message = "展览ID不能为空")
    private Long exhibitionId;

    @NotNull(message = "日期不能为空")
    private LocalDate slotDate;

    @NotNull(message = "开始时间不能为空")
    private LocalTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalTime endTime;

    @NotNull(message = "最大容量不能为空")
    private Integer maxCapacity;
}
