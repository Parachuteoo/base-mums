package com.base.mums.member.domain.coupon;

import java.time.LocalDateTime;

public interface CouponFlashSaleRecordRepository {

    boolean reserve(Long activityId, Long userId, LocalDateTime claimTime);

    void attachCoupon(Long activityId, Long userId, Long userCouponId);

    int rebindUser(Long sourceUserId, Long targetUserId);
}
