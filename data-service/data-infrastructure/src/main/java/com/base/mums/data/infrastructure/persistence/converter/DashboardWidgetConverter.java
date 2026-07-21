package com.base.mums.data.infrastructure.persistence.converter;

import com.base.mums.data.domain.dashboard.DashboardWidget;
import com.base.mums.data.infrastructure.persistence.po.DashboardWidgetPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DashboardWidgetConverter {

    DashboardWidgetConverter INSTANCE = Mappers.getMapper(DashboardWidgetConverter.class);

    DashboardWidget toDomain(DashboardWidgetPO po);

    DashboardWidgetPO toPO(DashboardWidget domain);

    List<DashboardWidget> toDomainList(List<DashboardWidgetPO> poList);

    List<DashboardWidgetPO> toPOList(List<DashboardWidget> domainList);
}
