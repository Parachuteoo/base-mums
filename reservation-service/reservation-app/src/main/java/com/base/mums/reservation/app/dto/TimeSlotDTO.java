package com.base.mums.reservation.app.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
public class TimeSlotDTO {

    private Long id;
    private Long exhibitionId;
    private LocalDate slotDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer maxCapacity;
    private Integer reservedCount;
    private Integer remainingCapacity;
    private Integer status;
    private boolean nearCapacity;
}
