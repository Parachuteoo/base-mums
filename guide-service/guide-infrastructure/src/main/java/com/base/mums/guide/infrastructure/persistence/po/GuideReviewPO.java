package com.base.mums.guide.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.base.mums.common.core.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("guide_review")
public class GuideReviewPO extends BaseEntity {

    private Long guideId;
    private Long appointmentId;
    private Long userId;
    private Integer score;
    private String comment;
}
