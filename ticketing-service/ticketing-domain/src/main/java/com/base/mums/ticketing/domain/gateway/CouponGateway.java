package com.base.mums.ticketing.domain.gateway;

import java.math.BigDecimal;

public interface CouponGateway {
    BigDecimal useCoupon(Long userId, String couponCode, String orderNo, BigDecimal orderAmount);
    void releaseCoupon(Long userId, String couponCode, String orderNo);
}
