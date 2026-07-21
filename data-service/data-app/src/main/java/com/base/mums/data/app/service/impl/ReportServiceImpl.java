package com.base.mums.data.app.service.impl;

import com.base.mums.data.app.dto.ReportDTO;
import com.base.mums.data.app.service.ReportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Service
public class ReportServiceImpl implements ReportService {

    private final JdbcTemplate ticketingJdbcTemplate;
    private final JdbcTemplate verificationJdbcTemplate;
    public ReportServiceImpl(
            @Qualifier("ticketingJdbcTemplate") JdbcTemplate ticketingJdbcTemplate,
            @Qualifier("verificationJdbcTemplate") JdbcTemplate verificationJdbcTemplate) {
        this.ticketingJdbcTemplate = ticketingJdbcTemplate;
        this.verificationJdbcTemplate = verificationJdbcTemplate;
    }

    @Override
    public ReportDTO generateDailyReport(LocalDate date) {
        LocalDate targetDate = date == null ? LocalDate.now() : date;
        LocalDateTime start = targetDate.atStartOfDay();
        LocalDateTime end = targetDate.plusDays(1).atStartOfDay();

        String visitorSql = "SELECT COUNT(*) FROM verify_record WHERE verify_status = 'SUCCESS' " +
                "AND create_time >= ? AND create_time < ?";
        Integer visitors = verificationJdbcTemplate.queryForObject(visitorSql, Integer.class, start, end);
        if (visitors == null) visitors = 0;

        // Query today's payment orders
        String paymentSql = "SELECT COUNT(*) AS order_count, " +
                "COALESCE(SUM(pay_amount - COALESCE(refund_amount, 0)), 0) AS total_revenue " +
                "FROM payment_order " +
                "WHERE order_status IN ('PAID', 'PARTIAL_REFUND', 'FULL_REFUND') " +
                "AND paid_time >= ? AND paid_time < ?";
        Map<String, Object> paymentResult = ticketingJdbcTemplate.queryForMap(paymentSql, start, end);
        Long orders = ((Number) paymentResult.get("order_count")).longValue();
        BigDecimal revenue = new BigDecimal(paymentResult.get("total_revenue").toString());

        // Build JSON summary
        String reportJson = String.format(
                "{\"visitors\":%d,\"orders\":%d,\"revenue\":%s,\"reportDate\":\"%s\"}",
                visitors, orders, revenue.toPlainString(), targetDate);

        return ReportDTO.builder()
                .type("DAILY")
                .data(reportJson)
                .generatedAt(LocalDateTime.now())
                .build();
    }

    @Override
    public ReportDTO getRevenueReport() {
        ReportDTO daily = generateDailyReport(LocalDate.now());
        daily.setType("REVENUE");
        return daily;
    }
}
