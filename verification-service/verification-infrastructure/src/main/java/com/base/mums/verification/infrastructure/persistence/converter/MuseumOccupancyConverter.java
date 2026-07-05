package com.base.mums.verification.infrastructure.persistence.converter;

import com.base.mums.verification.domain.occupancy.MuseumOccupancy;
import com.base.mums.verification.infrastructure.persistence.po.MuseumOccupancyPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface MuseumOccupancyConverter {
    MuseumOccupancyConverter INSTANCE = Mappers.getMapper(MuseumOccupancyConverter.class);
    MuseumOccupancy toDomain(MuseumOccupancyPO po);
    MuseumOccupancyPO toPO(MuseumOccupancy domain);
    List<MuseumOccupancy> toDomainList(List<MuseumOccupancyPO> poList);
}
