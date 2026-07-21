package com.base.mums.data.app.service;

import com.base.mums.data.app.dto.ReportDTO;

import java.time.LocalDate;

public interface ReportService {

    ReportDTO generateDailyReport(LocalDate date);

    ReportDTO getRevenueReport();
}
