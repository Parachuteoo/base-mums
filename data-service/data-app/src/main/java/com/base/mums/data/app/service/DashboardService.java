package com.base.mums.data.app.service;

import com.base.mums.data.app.dto.DashboardDTO;
import com.base.mums.data.app.dto.OccupancyItemDTO;

import java.util.List;

public interface DashboardService {

    DashboardDTO getDashboard();

    List<OccupancyItemDTO> getOccupancy();
}
