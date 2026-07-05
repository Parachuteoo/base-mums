package com.base.mums.guide.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.base.mums.common.core.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("guide_appointment")
public class GuideAppointmentPO extends BaseEntity {

    private Long userId;
    private Long guideId;
    private Long scheduleId;
    private Long exhibitionId;
    private Long ticketId;
    private LocalDate appointDate;
    private String appointStatus;
    private String remark;
}
