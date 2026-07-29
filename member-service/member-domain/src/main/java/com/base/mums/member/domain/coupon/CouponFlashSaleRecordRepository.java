package com.base.mums.member.domain.coupon;

import java.time.LocalDateTime;
import java.util.List;

public interface CouponFlashSaleRecordRepository {

    boolean reserve(Long activityId, Long userId, LocalDateTime claimTime);

    void attachCoupon(Long activityId, Long userId, Long userCouponId);

    List<Long> findClaimedUserIds(Long activityId);

    int rebindUser(Long sourceUserId, Long targetUserId);
}
