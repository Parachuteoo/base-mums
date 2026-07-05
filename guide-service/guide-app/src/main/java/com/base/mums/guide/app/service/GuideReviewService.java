package com.base.mums.guide.app.service;

import com.base.mums.guide.app.dto.GuideReviewCreateCommand;
import com.base.mums.guide.app.dto.GuideReviewDTO;

import java.util.List;

public interface GuideReviewService {

    GuideReviewDTO create(GuideReviewCreateCommand cmd);

    List<GuideReviewDTO> findByGuideId(Long guideId);
}
