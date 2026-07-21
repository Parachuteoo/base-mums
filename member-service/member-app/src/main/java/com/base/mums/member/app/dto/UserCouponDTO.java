package com.base.mums.member.app.dto;

import com.base.mums.member.domain.coupon.CouponAcquireType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class UserCouponDTO {

    private Long id;
    private Long templateId;
    private String couponCode;
    private String couponName;
    private String couponType;
    private CouponAcquireType acquireType;
    private BigDecimal discountValue;
    private BigDecimal minAmount;
    private BigDecimal maxDiscount;
    private String status;
    private LocalDateTime expireTime;
}
