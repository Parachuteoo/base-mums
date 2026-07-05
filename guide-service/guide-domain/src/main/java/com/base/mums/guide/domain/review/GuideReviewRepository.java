package com.base.mums.guide.domain.review;

import java.util.List;

public interface GuideReviewRepository {

    GuideReview save(GuideReview review);

    GuideReview findById(Long id);

    List<GuideReview> findByGuideId(Long guideId);

    GuideReview findByAppointmentId(Long appointmentId);
}
