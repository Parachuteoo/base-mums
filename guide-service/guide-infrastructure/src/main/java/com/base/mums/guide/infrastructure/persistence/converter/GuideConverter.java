package com.base.mums.guide.infrastructure.persistence.converter;

import com.base.mums.guide.domain.guide.Guide;
import com.base.mums.guide.infrastructure.persistence.po.GuidePO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface GuideConverter {

    GuideConverter INSTANCE = Mappers.getMapper(GuideConverter.class);

    Guide toDomain(GuidePO po);

    GuidePO toPO(Guide domain);

    List<Guide> toDomainList(List<GuidePO> poList);

    List<GuidePO> toPOList(List<Guide> domainList);
}
