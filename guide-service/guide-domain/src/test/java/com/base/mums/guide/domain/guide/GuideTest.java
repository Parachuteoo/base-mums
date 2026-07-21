package com.base.mums.guide.domain.guide;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

@DisplayName("Guide 导游领域实体")
class GuideTest {

    @Nested
    @DisplayName("isActive 是否活跃")
    class IsActiveTests {

        @Test
        @DisplayName("status=1 → true")
        void active() {
            Guide guide = Guide.builder().status(1).build();
            assertThat(guide.isActive()).isTrue();
        }

        @Test
        @DisplayName("status=null → false")
        void inactiveWhenNull() {
            Guide guide = Guide.builder().build();
            assertThat(guide.isActive()).isFalse();
        }

        @Test
        @DisplayName("status=0 → false")
        void inactiveWhenZero() {
            Guide guide = Guide.builder().status(0).build();
            assertThat(guide.isActive()).isFalse();
        }
    }

    @Nested
    @DisplayName("updateRating 累积评分算法")
    class UpdateRatingTests {

        @Test
        @DisplayName("首次评分 → rating=newScore, reviewCount=1")
        void firstRating() {
            Guide guide = Guide.builder().build();
            guide.updateRating(4);

            assertThat(guide.getRating()).isEqualByComparingTo("4");
            assertThat(guide.getReviewCount()).isEqualTo(1);
        }

        @Test
        @DisplayName("已有评分 4.0 (1条) + 5分 → 4.5")
        void cumulativeRating() {
            Guide guide = Guide.builder().rating(BigDecimal.valueOf(4.0)).reviewCount(1).build();
            guide.updateRating(5);

            // (4.0 * 1 + 5) / 2 = 4.5
            assertThat(guide.getRating()).isEqualByComparingTo("4.50");
            assertThat(guide.getReviewCount()).isEqualTo(2);
        }

        @Test
        @DisplayName("多条历史评分的平均值计算")
        void multipleReviews() {
            // 3.0 (1条) + 5分 = (3+5)/2 = 4.0
            Guide guide = Guide.builder().rating(BigDecimal.valueOf(3.0)).reviewCount(1).build();
            guide.updateRating(5);
            assertThat(guide.getRating()).isEqualByComparingTo("4.00");

            // 4.0 (2条) + 2分 = (8+2)/3 = 3.33
            guide.updateRating(2);
            assertThat(guide.getRating().doubleValue()).isCloseTo(3.33, within(0.01));
            assertThat(guide.getReviewCount()).isEqualTo(3);
        }

        @Test
        @DisplayName("reviewCount=null 时按 0 参与计算")
        void nullReviewCount() {
            // rating=4.0 but reviewCount=null → 视为 0 条历史评价
            // totalScore = 4.0 * 0 = 0
            // newRating = (0 + 2) / 1 = 2.00
            Guide guide = Guide.builder().rating(BigDecimal.valueOf(4.0)).build();
            guide.updateRating(2);

            assertThat(guide.getRating()).isEqualByComparingTo("2.00");
            assertThat(guide.getReviewCount()).isEqualTo(1);
        }
    }
}
