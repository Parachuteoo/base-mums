package com.base.mums.member.app.dto;

import com.base.mums.member.domain.coupon.CouponAcquireType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CouponTemplateDTO {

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
}
