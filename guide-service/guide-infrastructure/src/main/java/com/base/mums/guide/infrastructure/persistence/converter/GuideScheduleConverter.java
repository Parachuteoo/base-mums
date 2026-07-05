package com.base.mums.guide.infrastructure.persistence.converter;

import com.base.mums.guide.domain.schedule.GuideSchedule;
import com.base.mums.guide.infrastructure.persistence.po.GuideSchedulePO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface GuideScheduleConverter {

    GuideScheduleConverter INSTANCE = Mappers.getMapper(GuideScheduleConverter.class);

    GuideSchedule toDomain(GuideSchedulePO po);

    GuideSchedulePO toPO(GuideSchedule domain);

    List<GuideSchedule> toDomainList(List<GuideSchedulePO> poList);

    List<GuideSchedulePO> toPOList(List<GuideSchedule> domainList);
}
