package com.base.mums.guide.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.base.mums.common.core.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("guide")
public class GuidePO extends BaseEntity {

    private String name;
    private String avatar;
    private String languages;
    private String bio;
    private Integer status;
    private BigDecimal rating;
    private Integer reviewCount;
}
