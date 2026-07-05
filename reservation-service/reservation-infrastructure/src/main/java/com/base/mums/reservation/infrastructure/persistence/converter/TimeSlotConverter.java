package com.base.mums.reservation.infrastructure.persistence.converter;

import com.base.mums.reservation.domain.timeslot.TimeSlot;
import com.base.mums.reservation.infrastructure.persistence.po.TimeSlotPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TimeSlotConverter {

    TimeSlotConverter INSTANCE = Mappers.getMapper(TimeSlotConverter.class);

    TimeSlot toDomain(TimeSlotPO po);

    TimeSlotPO toPO(TimeSlot domain);

    List<TimeSlot> toDomainList(List<TimeSlotPO> poList);

    List<TimeSlotPO> toPOList(List<TimeSlot> domainList);
}
