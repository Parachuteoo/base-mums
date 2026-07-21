package com.base.mums.data.app.service.impl;

import com.base.mums.data.app.dto.ReportDTO;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReportServiceImplTest {

    @Test
    void dailyReportHonorsRequestedDateAndSubtractsRefunds() {
        JdbcTemplate ticketing = mock(JdbcTemplate.class);
        JdbcTemplate verification = mock(JdbcTemplate.class);
        ReportServiceImpl service = new ReportServiceImpl(ticketing, verification);
        LocalDate date = LocalDate.of(2026, 7, 17);
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();

        when(verification.queryForObject(anyString(), eq(Integer.class), eq(start), eq(end)))
                .thenReturn(8);
        when(ticketing.queryForMap(anyString(), eq(start), eq(end)))
                .thenReturn(Map.of("order_count", 3L, "total_revenue", new BigDecimal("54.00")));

        ReportDTO report = service.generateDailyReport(date);

        assertThat(report.getType()).isEqualTo("DAILY");
        assertThat(report.getData()).contains("\"reportDate\":\"2026-07-17\"");
        assertThat(report.getData()).contains("\"visitors\":8");
        assertThat(report.getData()).contains("\"orders\":3");
        assertThat(report.getData()).contains("\"revenue\":54.00");
        verify(ticketing).queryForMap(
                org.mockito.ArgumentMatchers.contains("pay_amount - COALESCE(refund_amount, 0)"),
                eq(start), eq(end));
    }
}
