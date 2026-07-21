package com.base.mums.data.app.assembler;

import com.base.mums.data.app.dto.DashboardDTO;
import com.base.mums.data.app.dto.OccupancyItemDTO;
import com.base.mums.data.app.dto.RevenueDTO;
import com.base.mums.data.domain.dashboard.DashboardGateway;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DashboardAssembler {

    OccupancyItemDTO toOccupancyDTO(DashboardGateway.OccupancyItem item);

    List<OccupancyItemDTO> toOccupancyDTOList(List<DashboardGateway.OccupancyItem> items);

    @Mapping(target = "exhibitionId", source = "exhibitionId")
    @Mapping(target = "exhibitionName", source = "exhibitionName")
    @Mapping(target = "visitorCount", source = "visitorCount")
    DashboardDTO.PopularExhibitionDTO toPopularDTO(DashboardGateway.PopularExhibition item);

    List<DashboardDTO.PopularExhibitionDTO> toPopularDTOList(List<DashboardGateway.PopularExhibition> items);
}
