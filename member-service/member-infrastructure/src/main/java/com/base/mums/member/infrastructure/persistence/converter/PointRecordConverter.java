package com.base.mums.member.infrastructure.persistence.converter;

import com.base.mums.member.domain.point.PointRecord;
import com.base.mums.member.infrastructure.persistence.po.PointRecordPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PointRecordConverter {

    PointRecordConverter INSTANCE = Mappers.getMapper(PointRecordConverter.class);

    PointRecord toDomain(PointRecordPO po);

    PointRecordPO toPO(PointRecord domain);

    List<PointRecord> toDomainList(List<PointRecordPO> poList);

    List<PointRecordPO> toPOList(List<PointRecord> domainList);
}
