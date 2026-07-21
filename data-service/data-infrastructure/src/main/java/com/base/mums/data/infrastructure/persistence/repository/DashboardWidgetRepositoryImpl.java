package com.base.mums.data.infrastructure.persistence.repository;

import com.base.mums.data.domain.dashboard.DashboardWidget;
import com.base.mums.data.domain.dashboard.DashboardWidgetRepository;
import com.base.mums.data.infrastructure.persistence.converter.DashboardWidgetConverter;
import com.base.mums.data.infrastructure.persistence.mapper.DashboardWidgetMapper;
import com.base.mums.data.infrastructure.persistence.po.DashboardWidgetPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DashboardWidgetRepositoryImpl implements DashboardWidgetRepository {

    private final DashboardWidgetMapper dashboardWidgetMapper;
    private final DashboardWidgetConverter dashboardWidgetConverter;

    @Override
    public DashboardWidget save(DashboardWidget widget) {
        DashboardWidgetPO po = dashboardWidgetConverter.toPO(widget);
        if (po.getId() == null) {
            dashboardWidgetMapper.insert(po);
            po = dashboardWidgetMapper.selectById(po.getId());
        } else {
            dashboardWidgetMapper.updateById(po);
        }
        DashboardWidget result = dashboardWidgetConverter.toDomain(po);
        if (po.getId() != null && result.getId() == null) {
            result.setId(po.getId());
        }
        return result;
    }

    @Override
    public List<DashboardWidget> findAll() {
        List<DashboardWidgetPO> poList = dashboardWidgetMapper.selectList(null);
        return dashboardWidgetConverter.toDomainList(poList);
    }

    @Override
    public int updateById(DashboardWidget widget) {
        DashboardWidgetPO po = dashboardWidgetConverter.toPO(widget);
        return dashboardWidgetMapper.updateById(po);
    }

    @Override
    public int deleteById(Long id) {
        return dashboardWidgetMapper.deleteById(id);
    }
}
