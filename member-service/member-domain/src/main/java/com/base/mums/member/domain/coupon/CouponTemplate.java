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
}
