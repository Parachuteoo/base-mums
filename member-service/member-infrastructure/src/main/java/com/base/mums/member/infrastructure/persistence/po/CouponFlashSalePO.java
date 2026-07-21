package com.base.mums.member.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.base.mums.common.core.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("coupon_flash_sale")
public class CouponFlashSalePO extends BaseEntity {

    private Long templateId;
    private String activityName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int totalStock;
    private int remainingStock;
    private int perUserLimit;
    private Integer status;
    @Version
    private Integer version;
}
