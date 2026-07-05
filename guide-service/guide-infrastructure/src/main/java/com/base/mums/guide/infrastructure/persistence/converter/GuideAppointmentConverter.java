package com.base.mums.guide.infrastructure.persistence.converter;

import com.base.mums.guide.domain.appointment.GuideAppointment;
import com.base.mums.guide.infrastructure.persistence.po.GuideAppointmentPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface GuideAppointmentConverter {

    GuideAppointmentConverter INSTANCE = Mappers.getMapper(GuideAppointmentConverter.class);

    GuideAppointment toDomain(GuideAppointmentPO po);

    GuideAppointmentPO toPO(GuideAppointment domain);

    List<GuideAppointment> toDomainList(List<GuideAppointmentPO> poList);

    List<GuideAppointmentPO> toPOList(List<GuideAppointment> domainList);
}
