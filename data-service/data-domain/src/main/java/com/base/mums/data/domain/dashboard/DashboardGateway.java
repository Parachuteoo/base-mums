package com.base.mums.data.domain.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

public interface DashboardGateway {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    class OccupancyItem {
        private Long exhibitionId;
        private String exhibitionName;
        private String venue;
        private Integer current;
        private Integer max;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    class PopularExhibition {
        private Long exhibitionId;
        private String exhibitionName;
        private Long visitorCount;
    }

    int getTodayVisitors();

    BigDecimal getTodayRevenue();

    List<OccupancyItem> getOccupancyNow();

    List<PopularExhibition> getPopularExhibitions();
}
