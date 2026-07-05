package com.base.mums.guide.app.dto;

import lombok.Data;

@Data
public class GuideAppointmentCreateCommand {

    private Long guideId;
    private Long scheduleId;
    private Long exhibitionId;
    private Long userId;
    private String remark;
}
