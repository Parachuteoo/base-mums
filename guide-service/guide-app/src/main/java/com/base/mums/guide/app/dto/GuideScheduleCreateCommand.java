package com.base.mums.guide.app.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class GuideScheduleCreateCommand {

    private Long guideId;
    private LocalDate scheduleDate;
    private LocalTime startTime;
    private LocalTime endTime;
}
