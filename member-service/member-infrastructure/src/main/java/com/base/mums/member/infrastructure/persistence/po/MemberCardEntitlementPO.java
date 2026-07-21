package com.base.mums.member.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.base.mums.common.core.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("member_card_entitlement")
public class MemberCardEntitlementPO extends BaseEntity {
    private Long memberId;
    private String cardType;
    private LocalDateTime serviceStartAt;
    private LocalDateTime expireAt;
}
