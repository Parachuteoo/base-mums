package com.base.mums.guide.app.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class GuideAppointmentDTO {

    private Long id;
    private Long userId;
    private Long guideId;
    private Long scheduleId;
    private Long exhibitionId;
    private Long ticketId;
    private LocalDate appointDate;
    private String appointStatus;
    private String remark;
    private LocalDateTime createTime;
}
