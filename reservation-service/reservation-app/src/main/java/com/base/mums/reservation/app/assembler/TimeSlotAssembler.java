package com.base.mums.reservation.app.assembler;

import com.base.mums.reservation.app.dto.TimeSlotCreateCommand;
import com.base.mums.reservation.app.dto.TimeSlotDTO;
import com.base.mums.reservation.domain.timeslot.TimeSlot;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TimeSlotAssembler {

    TimeSlot toDomain(TimeSlotCreateCommand cmd);

    @Mapping(target = "remainingCapacity", expression = "java(slot.remainingCapacity())")
    @Mapping(target = "nearCapacity", expression = "java(slot.isNearCapacity())")
    TimeSlotDTO toDTO(TimeSlot slot);

    List<TimeSlotDTO> toDTOList(List<TimeSlot> slots);
}
