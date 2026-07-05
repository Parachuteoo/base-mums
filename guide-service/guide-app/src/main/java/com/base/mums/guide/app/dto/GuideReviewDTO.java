package com.base.mums.guide.app.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class GuideReviewDTO {

    private Long id;
    private Long guideId;
    private Long appointmentId;
    private Long userId;
    private Integer score;
    private String comment;
    private LocalDateTime createTime;
}
