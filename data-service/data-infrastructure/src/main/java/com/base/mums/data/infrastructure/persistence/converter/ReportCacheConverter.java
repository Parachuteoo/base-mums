package com.base.mums.data.infrastructure.persistence.converter;

import com.base.mums.data.domain.report.ReportCache;
import com.base.mums.data.infrastructure.persistence.po.ReportCachePO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ReportCacheConverter {

    ReportCacheConverter INSTANCE = Mappers.getMapper(ReportCacheConverter.class);

    ReportCache toDomain(ReportCachePO po);

    ReportCachePO toPO(ReportCache domain);

    List<ReportCache> toDomainList(List<ReportCachePO> poList);

    List<ReportCachePO> toPOList(List<ReportCache> domainList);
}
