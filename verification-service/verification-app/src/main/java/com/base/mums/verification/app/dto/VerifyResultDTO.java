package com.base.mums.verification.app.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
public class VerifyResultDTO {
    private boolean success;
    private String ticketNo;
    private String ticketType;
    private String message;
    private Integer occupancyAfter;
    private Integer maxCapacity;
    private Long exhibitionId;
    private LocalDate slotDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String deviceId;
}
