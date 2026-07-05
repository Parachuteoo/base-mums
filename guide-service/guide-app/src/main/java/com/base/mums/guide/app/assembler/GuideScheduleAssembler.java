package com.base.mums.guide.app.assembler;

import com.base.mums.guide.app.dto.GuideScheduleCreateCommand;
import com.base.mums.guide.app.dto.GuideScheduleDTO;
import com.base.mums.guide.domain.schedule.GuideSchedule;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface GuideScheduleAssembler {

    GuideSchedule toDomain(GuideScheduleCreateCommand cmd);

    GuideScheduleDTO toDTO(GuideSchedule schedule);

    List<GuideScheduleDTO> toDTOList(List<GuideSchedule> schedules);
}
