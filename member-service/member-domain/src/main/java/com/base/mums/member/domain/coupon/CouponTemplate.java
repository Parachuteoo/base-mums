package com.base.mums.member.domain.coupon;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponTemplate {

    private Long id;
    private String couponName;
    private String couponType;
    private CouponAcquireType acquireType;
    private BigDecimal discountValue;
    private BigDecimal minAmount;
    private BigDecimal maxDiscount;
    private int pointsRequired;
    private int validDays;
    private Integer status;

    /** Returns true when the template is considered active (status == 1). */
    public boolean isActive() {
        return status != null && status == 1;
    }

    public boolean isPointsExchange() {
        return CouponAcquireType.fromNullable(acquireType) == CouponAcquireType.POINTS;
    }

    public boolean isFlashSale() {
        return acquireType == CouponAcquireType.FLASH_SALE;
    }

    public boolean canApply(BigDecimal orderAmount) {
        BigDecimal threshold = minAmount != null ? minAmount : BigDecimal.ZERO;
        return orderAmount != null && orderAmount.compareTo(threshold) >= 0;
    }

    public BigDecimal calculateDiscount(BigDecimal orderAmount) {
        if (!canApply(orderAmount)) {
            return BigDecimal.ZERO;
        }

        BigDecimal discount;
        if ("DISCOUNT".equalsIgnoreCase(couponType)) {
            BigDecimal rate = discountValue != null ? discountValue : BigDecimal.ONE;
            discount = orderAmount.multiply(BigDecimal.ONE.subtract(rate));
        } else {
            discount = discountValue != null ? discountValue : BigDecimal.ZERO;
        }

        if (maxDiscount != null && maxDiscount.compareTo(BigDecimal.ZERO) > 0) {
            discount = discount.min(maxDiscount);
        }
        return discount.max(BigDecimal.ZERO).min(orderAmount).setScale(2, java.math.RoundingMode.HALF_UP);
    }
}
