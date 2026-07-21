package com.base.mums.guide.domain.review;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("GuideReview 导游评价领域实体")
class GuideReviewTest {

    @ParameterizedTest
    @DisplayName("合法评分 1-5 → true")
    @ValueSource(ints = {1, 2, 3, 4, 5})
    void validScores(int score) {
        GuideReview review = GuideReview.builder().score(score).build();
        assertThat(review.isScoreValid()).isTrue();
    }

    @ParameterizedTest
    @DisplayName("非法评分 0, 6 → false")
    @ValueSource(ints = {0, 6})
    void invalidScores(int score) {
        GuideReview review = GuideReview.builder().score(score).build();
        assertThat(review.isScoreValid()).isFalse();
    }

    @Test
    @DisplayName("score=null → false")
    void nullScore() {
        GuideReview review = GuideReview.builder().build();
        assertThat(review.isScoreValid()).isFalse();
    }
}
