package com.base.mums.exhibition.app.assembler;

import com.base.mums.exhibition.app.dto.ExhibitionCreateCommand;
import com.base.mums.exhibition.app.dto.ExhibitionDTO;
import com.base.mums.exhibition.app.dto.ExhibitionUpdateCommand;
import com.base.mums.exhibition.domain.exhibition.Exhibition;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ExhibitionAssembler {

    Exhibition toDomain(ExhibitionCreateCommand cmd);

    Exhibition toDomain(ExhibitionUpdateCommand cmd);

    ExhibitionDTO toDTO(Exhibition exhibition);

    List<ExhibitionDTO> toDTOList(List<Exhibition> exhibitions);
}
