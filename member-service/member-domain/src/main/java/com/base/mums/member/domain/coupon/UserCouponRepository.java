package com.base.mums.member.domain.coupon;

import java.util.List;
import java.util.Optional;

public interface UserCouponRepository {

    UserCoupon save(UserCoupon coupon);

    Optional<UserCoupon> findById(Long id);

    List<UserCoupon> findByUserId(Long userId);

    Optional<UserCoupon> findByCouponCode(String couponCode);

    int batchSave(List<UserCoupon> coupons);

    int updateStatus(Long id, String status);

    int markUsedIfUnused(Long id, String orderNo, java.time.LocalDateTime usedTime);

    int releaseIfUsedByOrder(Long id, String orderNo);

    int rebindUser(Long sourceUserId, Long targetUserId);
}
