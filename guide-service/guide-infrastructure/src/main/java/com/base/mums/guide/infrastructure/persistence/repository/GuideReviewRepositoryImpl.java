package com.base.mums.guide.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.mums.guide.domain.review.GuideReview;
import com.base.mums.guide.domain.review.GuideReviewRepository;
import com.base.mums.guide.infrastructure.persistence.converter.GuideReviewConverter;
import com.base.mums.guide.infrastructure.persistence.mapper.GuideReviewMapper;
import com.base.mums.guide.infrastructure.persistence.po.GuideReviewPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GuideReviewRepositoryImpl implements GuideReviewRepository {

    private final GuideReviewMapper guideReviewMapper;
    private final GuideReviewConverter guideReviewConverter;

    @Override
    public GuideReview save(GuideReview review) {
        GuideReviewPO po = guideReviewConverter.toPO(review);
        if (po.getId() == null) {
            guideReviewMapper.insert(po);
            po = guideReviewMapper.selectById(po.getId());
        } else {
            guideReviewMapper.updateById(po);
        }
        GuideReview result = guideReviewConverter.toDomain(po);
        if (po.getId() != null && result.getId() == null) result.setId(po.getId());
        return result;
    }

    @Override
    public GuideReview findById(Long id) {
        GuideReviewPO po = guideReviewMapper.selectById(id);
        return guideReviewConverter.toDomain(po);
    }

    @Override
    public List<GuideReview> findByGuideId(Long guideId) {
        LambdaQueryWrapper<GuideReviewPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GuideReviewPO::getGuideId, guideId);
        wrapper.orderByDesc(GuideReviewPO::getCreateTime);
        List<GuideReviewPO> poList = guideReviewMapper.selectList(wrapper);
        return guideReviewConverter.toDomainList(poList);
    }

    @Override
    public GuideReview findByAppointmentId(Long appointmentId) {
        LambdaQueryWrapper<GuideReviewPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GuideReviewPO::getAppointmentId, appointmentId);
        GuideReviewPO po = guideReviewMapper.selectOne(wrapper);
        return guideReviewConverter.toDomain(po);
    }
}
