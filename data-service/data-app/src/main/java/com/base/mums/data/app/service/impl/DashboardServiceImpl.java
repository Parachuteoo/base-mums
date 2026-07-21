package com.base.mums.data.app.service.impl;

import com.base.mums.data.app.assembler.DashboardAssembler;
import com.base.mums.data.app.dto.DashboardDTO;
import com.base.mums.data.app.dto.OccupancyItemDTO;
import com.base.mums.data.app.dto.RevenueDTO;
import com.base.mums.data.app.service.DashboardService;
import com.base.mums.data.domain.dashboard.DashboardGateway;
import com.base.mums.data.domain.dashboard.DashboardGateway.OccupancyItem;
import com.base.mums.data.domain.dashboard.DashboardGateway.PopularExhibition;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final DashboardGateway dashboardGateway;
    private final DashboardAssembler dashboardAssembler;

    @Override
    public DashboardDTO getDashboard() {
        int todayVisitors = dashboardGateway.getTodayVisitors();
        BigDecimal todayRevenue = dashboardGateway.getTodayRevenue();
        List<OccupancyItem> occupancyItems = dashboardGateway.getOccupancyNow();
        List<PopularExhibition> popularExhibitions = occupancyItems.stream()
                .sorted((left, right) -> Integer.compare(right.getCurrent(), left.getCurrent()))
                .limit(10)
                .map(item -> PopularExhibition.builder()
                        .exhibitionId(item.getExhibitionId())
                        .exhibitionName(item.getExhibitionName())
                        .visitorCount(item.getCurrent().longValue())
                        .build())
                .toList();

        RevenueDTO revenue = RevenueDTO.builder()
                .todayRevenue(todayRevenue)
                .todayOrders(0L) // Will be computed by caller if needed
                .todayVisitors(todayVisitors)
                .build();

        List<OccupancyItemDTO> occupancyDTOs = dashboardAssembler.toOccupancyDTOList(occupancyItems);
        List<DashboardDTO.PopularExhibitionDTO> popularDTOs = dashboardAssembler.toPopularDTOList(popularExhibitions);

        return DashboardDTO.builder()
                .revenue(revenue)
                .occupancy(occupancyDTOs)
                .popularExhibitions(popularDTOs)
                .todayVisitors(todayVisitors)
                .build();
    }

    @Override
    public List<OccupancyItemDTO> getOccupancy() {
        List<OccupancyItem> items = dashboardGateway.getOccupancyNow();
        return dashboardAssembler.toOccupancyDTOList(items);
    }
}
