package com.base.mums.member.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.base.mums.member.domain.coupon.CouponFlashSaleRecordRepository;
import com.base.mums.member.infrastructure.persistence.mapper.CouponFlashSaleRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CouponFlashSaleRecordRepositoryImpl implements CouponFlashSaleRecordRepository {

    private final CouponFlashSaleRecordMapper mapper;

    @Override
    public boolean reserve(Long activityId, Long userId, LocalDateTime claimTime) {
        return mapper.reserve(IdWorker.getId(), activityId, userId, claimTime) == 1;
    }

    @Override
    public void attachCoupon(Long activityId, Long userId, Long userCouponId) {
        mapper.attachCoupon(activityId, userId, userCouponId);
    }

    @Override
    public List<Long> findClaimedUserIds(Long activityId) {
        return mapper.findClaimedUserIds(activityId);
    }

    @Override
    public int rebindUser(Long sourceUserId, Long targetUserId) {
        return mapper.rebindUser(sourceUserId, targetUserId);
    }
}
