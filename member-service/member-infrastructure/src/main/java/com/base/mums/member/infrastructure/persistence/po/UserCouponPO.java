package com.base.mums.member.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.base.mums.common.core.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_coupon")
public class UserCouponPO extends BaseEntity {

    private Long userId;
    private Long templateId;
    private String couponCode;
    private String status;
    private String usedOrderNo;
    private LocalDateTime usedTime;
    private LocalDateTime expireTime;
}
