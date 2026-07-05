package com.base.mums.guide.app.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class GuideReviewCreateCommand {

    private Long guideId;
    private Long appointmentId;
    private Long userId;

    @Min(value = 1, message = "评分最低为1")
    @Max(value = 5, message = "评分最高为5")
    private Integer score;

    private String comment;
}
