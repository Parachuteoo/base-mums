package com.base.mums.data.domain.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardWidget {

    private Long id;
    private String widgetName;
    private String widgetType;
    private String config;
    private Integer position;
    private Integer status;
}
