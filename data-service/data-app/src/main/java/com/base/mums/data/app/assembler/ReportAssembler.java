package com.base.mums.data.app.assembler;

import com.base.mums.data.app.dto.ReportDTO;
import com.base.mums.data.domain.report.ReportCache;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReportAssembler {

    @Mapping(target = "type", source = "reportType")
    @Mapping(target = "data", source = "reportData")
    @Mapping(target = "generatedAt", source = "generatedAt")
    ReportDTO toDTO(ReportCache reportCache);
}
