package com.base.mums.data.adapter.controller;

import com.base.mums.data.app.dto.DashboardDTO;
import com.base.mums.data.app.dto.OccupancyItemDTO;
import com.base.mums.data.app.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/live")
    public DashboardDTO getLiveDashboard() {
        return dashboardService.getDashboard();
    }

    @GetMapping("/occupancy")
    public List<OccupancyItemDTO> getOccupancy() {
        return dashboardService.getOccupancy();
    }
}
