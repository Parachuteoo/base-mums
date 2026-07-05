package com.base.mums.guide.domain.guide;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Guide {

    private Long id;
    private String name;
    private String avatar;
    private String languages;
    private String bio;
    private Integer status;
    private BigDecimal rating;
    private Integer reviewCount;

    public boolean isActive() {
        return status != null && status == 1;
    }

    public void updateRating(int newScore) {
        if (this.rating == null) {
            this.rating = BigDecimal.valueOf(newScore);
            this.reviewCount = 1;
            return;
        }
        BigDecimal totalScore = this.rating.multiply(BigDecimal.valueOf(this.reviewCount == null ? 0 : this.reviewCount));
        int newReviewCount = (this.reviewCount == null ? 0 : this.reviewCount) + 1;
        BigDecimal newTotalScore = totalScore.add(BigDecimal.valueOf(newScore));
        this.rating = newTotalScore.divide(BigDecimal.valueOf(newReviewCount), 2, BigDecimal.ROUND_HALF_UP);
        this.reviewCount = newReviewCount;
    }
}
