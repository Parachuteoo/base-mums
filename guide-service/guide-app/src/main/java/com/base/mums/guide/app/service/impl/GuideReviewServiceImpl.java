package com.base.mums.guide.app.service.impl;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.guide.app.assembler.GuideReviewAssembler;
import com.base.mums.guide.app.dto.GuideReviewCreateCommand;
import com.base.mums.guide.app.dto.GuideReviewDTO;
import com.base.mums.guide.app.service.GuideReviewService;
import com.base.mums.guide.domain.appointment.GuideAppointment;
import com.base.mums.guide.domain.appointment.GuideAppointmentRepository;
import com.base.mums.guide.domain.guide.Guide;
import com.base.mums.guide.domain.guide.GuideRepository;
import com.base.mums.guide.domain.review.GuideReview;
import com.base.mums.guide.domain.review.GuideReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class GuideReviewServiceImpl implements GuideReviewService {

    private final GuideReviewRepository reviewRepository;
    private final GuideAppointmentRepository appointmentRepository;
    private final GuideRepository guideRepository;
    private final GuideReviewAssembler reviewAssembler;

    @Override
    public GuideReviewDTO create(GuideReviewCreateCommand cmd) {
        // Validate appointment exists and is COMPLETED
        GuideAppointment appointment = appointmentRepository.findById(cmd.getAppointmentId());
        if (appointment == null) {
            throw new BusinessException(400, "预约不存在");
        }

        if (!GuideAppointment.STATUS_COMPLETED.equals(appointment.getAppointStatus())) {
            throw new BusinessException(400, "只有已完成的预约才能评价");
        }

        if (cmd.getUserId() == null || !cmd.getUserId().equals(appointment.getUserId())) {
            throw new BusinessException(403, "无权评价该预约");
        }
        if (!cmd.getGuideId().equals(appointment.getGuideId())) {
            throw new BusinessException(400, "讲解员与预约不匹配");
        }

        // Check if already reviewed
        GuideReview existingReview = reviewRepository.findByAppointmentId(cmd.getAppointmentId());
        if (existingReview != null) {
            throw new BusinessException(400, "该预约已评价，不可重复评价");
        }

        // Validate guide exists
        Guide guide = guideRepository.findById(cmd.getGuideId());
        if (guide == null) {
            throw new BusinessException(400, "导游不存在");
        }

        // Create review
        GuideReview review = reviewAssembler.toDomain(cmd);
        review = reviewRepository.save(review);

        // Update guide rating
        guide.updateRating(cmd.getScore());
        guideRepository.updateRating(guide.getId(), guide.getRating(), guide.getReviewCount());

        log.info("评价创建成功: id={}, guideId={}, score={}", review.getId(), review.getGuideId(), review.getScore());
        return reviewAssembler.toDTO(review);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GuideReviewDTO> findByGuideId(Long guideId) {
        List<GuideReview> reviews = reviewRepository.findByGuideId(guideId);
        return reviewAssembler.toDTOList(reviews);
    }
}
