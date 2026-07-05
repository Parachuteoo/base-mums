package com.base.mums.guide.domain.review;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GuideReview {

    private Long id;
    private Long guideId;
    private Long appointmentId;
    private Long userId;
    private Integer score;
    private String comment;

    public boolean isScoreValid() {
        return score != null && score >= 1 && score <= 5;
    }
}
