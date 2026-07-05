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
    private String memberCardNo;
    private LocalDateTime cardExpireAt;
}
