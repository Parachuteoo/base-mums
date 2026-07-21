package com.base.mums.member.domain.coupon;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CouponTemplateTest {

    @Test
    void cashCouponHonorsThresholdAndAmount() {
        CouponTemplate coupon = CouponTemplate.builder()
                .couponType("CASH")
                .discountValue(new BigDecimal("20"))
                .minAmount(new BigDecimal("80"))
                .maxDiscount(new BigDecimal("20"))
                .build();

        assertFalse(coupon.canApply(new BigDecimal("60")));
        assertEquals(new BigDecimal("0"), coupon.calculateDiscount(new BigDecimal("60")));
        assertTrue(coupon.canApply(new BigDecimal("120")));
        assertEquals(new BigDecimal("20.00"), coupon.calculateDiscount(new BigDecimal("120")));
    }

    @Test
    void percentageCouponUsesRateAndMaximumDiscount() {
        CouponTemplate coupon = CouponTemplate.builder()
                .couponType("DISCOUNT")
                .discountValue(new BigDecimal("0.90"))
                .minAmount(new BigDecimal("50"))
                .maxDiscount(new BigDecimal("50"))
                .build();

        assertEquals(new BigDecimal("10.00"), coupon.calculateDiscount(new BigDecimal("100")));
        assertEquals(new BigDecimal("50.00"), coupon.calculateDiscount(new BigDecimal("800")));
    }

    @Test
    void acquisitionChannelIsExplicitAndExclusive() {
        CouponTemplate pointsCoupon = CouponTemplate.builder()
                .acquireType(CouponAcquireType.POINTS)
                .pointsRequired(120)
                .build();
        CouponTemplate flashCoupon = CouponTemplate.builder()
                .acquireType(CouponAcquireType.FLASH_SALE)
                .pointsRequired(0)
                .build();

        assertTrue(pointsCoupon.isPointsExchange());
        assertFalse(pointsCoupon.isFlashSale());
        assertTrue(flashCoupon.isFlashSale());
        assertFalse(flashCoupon.isPointsExchange());
    }
}
