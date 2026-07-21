package com.base.mums.data.domain.dashboard;

import java.util.List;

public interface DashboardWidgetRepository {

    DashboardWidget save(DashboardWidget widget);

    List<DashboardWidget> findAll();

    int updateById(DashboardWidget widget);

    int deleteById(Long id);
}
