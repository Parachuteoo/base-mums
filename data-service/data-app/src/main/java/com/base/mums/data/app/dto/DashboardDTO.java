package com.base.mums.data.app.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDTO {

    private RevenueDTO revenue;
    private List<OccupancyItemDTO> occupancy;
    private List<PopularExhibitionDTO> popularExhibitions;
    private Integer todayVisitors;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PopularExhibitionDTO {
        private Long exhibitionId;
        private String exhibitionName;
        private Long visitorCount;
    }
}
