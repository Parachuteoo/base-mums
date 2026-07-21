package com.base.mums.data.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.base.mums.common.core.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dashboard_widget")
public class DashboardWidgetPO extends BaseEntity {

    private String widgetName;
    private String widgetType;
    private String config;
    private Integer position;
    private Integer status;
}
