package com.base.mums.guide.app.assembler;

import com.base.mums.guide.app.dto.GuideCreateCommand;
import com.base.mums.guide.app.dto.GuideDTO;
import com.base.mums.guide.domain.guide.Guide;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface GuideAssembler {

    Guide toDomain(GuideCreateCommand cmd);

    GuideDTO toDTO(Guide guide);

    List<GuideDTO> toDTOList(List<Guide> guides);
}
