package com.base.mums.member.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.base.mums.common.core.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("member")
public class MemberPO extends BaseEntity {

    private Long userId;
    private String level;
    private int totalPoints;
    private int availablePoints;
    private LocalDateTime joinTime;
    private String memberCardNo;
    private String cardType;
    private String cardStatus;
    private LocalDateTime cardStartAt;
    private LocalDateTime cardExpireAt;
}
