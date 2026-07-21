package com.base.mums.member.app.dto;

import com.base.mums.member.domain.coupon.CouponAcquireType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class CouponFlashSaleDTO {

    private Long id;
    private Long templateId;
    private String activityName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int totalStock;
    private int remainingStock;
    private int perUserLimit;
    private Integer status;
    private String saleStatus;
    private LocalDateTime serverTime;
    private String couponName;
    private String couponType;
    private CouponAcquireType acquireType;
    private BigDecimal discountValue;
    private BigDecimal minAmount;
    private int pointsRequired;
    private int validDays;
}
