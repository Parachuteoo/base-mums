package com.base.mums.member.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.base.mums.common.core.base.BaseEntity;
import com.base.mums.member.domain.coupon.CouponAcquireType;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("coupon_template")
public class CouponTemplatePO extends BaseEntity {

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
