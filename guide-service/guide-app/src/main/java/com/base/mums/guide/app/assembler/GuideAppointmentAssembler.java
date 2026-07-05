package com.base.mums.guide.app.assembler;

import com.base.mums.guide.app.dto.GuideAppointmentCreateCommand;
import com.base.mums.guide.app.dto.GuideAppointmentDTO;
import com.base.mums.guide.domain.appointment.GuideAppointment;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface GuideAppointmentAssembler {

    GuideAppointment toDomain(GuideAppointmentCreateCommand cmd);

    GuideAppointmentDTO toDTO(GuideAppointment appointment);

    List<GuideAppointmentDTO> toDTOList(List<GuideAppointment> appointments);
}
