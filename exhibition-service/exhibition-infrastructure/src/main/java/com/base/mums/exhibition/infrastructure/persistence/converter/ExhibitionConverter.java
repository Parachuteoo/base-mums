package com.base.mums.exhibition.infrastructure.persistence.converter;

import com.base.mums.exhibition.domain.exhibition.Exhibition;
import com.base.mums.exhibition.infrastructure.persistence.po.ExhibitionPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ExhibitionConverter {

    ExhibitionConverter INSTANCE = Mappers.getMapper(ExhibitionConverter.class);

    Exhibition toDomain(ExhibitionPO po);

    ExhibitionPO toPO(Exhibition domain);

    List<Exhibition> toDomainList(List<ExhibitionPO> poList);

    List<ExhibitionPO> toPOList(List<Exhibition> domainList);
}
