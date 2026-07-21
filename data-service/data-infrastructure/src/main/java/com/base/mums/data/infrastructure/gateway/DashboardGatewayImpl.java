package com.base.mums.data.infrastructure.gateway;

import com.base.mums.data.domain.dashboard.DashboardGateway;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class DashboardGatewayImpl implements DashboardGateway {

    private final JdbcTemplate ticketingJdbcTemplate;
    private final JdbcTemplate verificationJdbcTemplate;
    private final JdbcTemplate exhibitionJdbcTemplate;
    private final JdbcTemplate reservationJdbcTemplate;

    public DashboardGatewayImpl(
            @Qualifier("ticketingJdbcTemplate") JdbcTemplate ticketingJdbcTemplate,
            @Qualifier("verificationJdbcTemplate") JdbcTemplate verificationJdbcTemplate,
            @Qualifier("exhibitionJdbcTemplate") JdbcTemplate exhibitionJdbcTemplate,
            @Qualifier("reservationJdbcTemplate") JdbcTemplate reservationJdbcTemplate) {
        this.ticketingJdbcTemplate = ticketingJdbcTemplate;
        this.verificationJdbcTemplate = verificationJdbcTemplate;
        this.exhibitionJdbcTemplate = exhibitionJdbcTemplate;
        this.reservationJdbcTemplate = reservationJdbcTemplate;
    }

    @Override
    public int getTodayVisitors() {
        String sql = "SELECT COUNT(*) FROM verify_record WHERE verify_status = 'SUCCESS' " +
                "AND create_time >= CURDATE() AND create_time < CURDATE() + INTERVAL 1 DAY";
        Integer count = verificationJdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }

    @Override
    public BigDecimal getTodayRevenue() {
        String sql = "SELECT COALESCE(SUM(pay_amount - COALESCE(refund_amount, 0)), 0) FROM payment_order " +
                "WHERE order_status IN ('PAID', 'PARTIAL_REFUND', 'FULL_REFUND') " +
                "AND paid_time >= CURDATE() AND paid_time < CURDATE() + INTERVAL 1 DAY";
        return ticketingJdbcTemplate.queryForObject(sql, BigDecimal.class);
    }

    @Override
    public List<OccupancyItem> getOccupancyNow() {
        String exhibitionSql = "SELECT id AS exhibition_id, exhibition_name, venue " +
                "FROM exhibition WHERE status = 1 AND deleted = 0";
        String capacitySql = "SELECT exhibition_id, SUM(reserved_count) AS current_count, " +
                "SUM(max_capacity) AS max_count FROM exhibition_time_slot " +
                "WHERE slot_date = CURDATE() AND status = 1 AND deleted = 0 GROUP BY exhibition_id";

        List<Map<String, Object>> exhibitions = exhibitionJdbcTemplate.queryForList(exhibitionSql);
        Map<Long, Map<String, Object>> capacities = reservationJdbcTemplate.queryForList(capacitySql).stream()
                .collect(Collectors.toMap(
                        row -> ((Number) row.get("exhibition_id")).longValue(),
                        Function.identity()));

        return exhibitions.stream().map(row -> {
            Long exhibitionId = ((Number) row.get("exhibition_id")).longValue();
            String exhibitionName = (String) row.get("exhibition_name");
            String venue = (String) row.get("venue");
            Map<String, Object> capacity = capacities.get(exhibitionId);
            Integer currentCount = capacity == null ? 0 : ((Number) capacity.get("current_count")).intValue();
            Integer maxCount = capacity == null ? 0 : ((Number) capacity.get("max_count")).intValue();
            return OccupancyItem.builder()
                    .exhibitionId(exhibitionId)
                    .exhibitionName(exhibitionName)
                    .venue(venue)
                    .current(currentCount)
                    .max(maxCount)
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    public List<PopularExhibition> getPopularExhibitions() {
        return getOccupancyNow().stream()
                .sorted((left, right) -> Integer.compare(right.getCurrent(), left.getCurrent()))
                .limit(10)
                .map(item -> PopularExhibition.builder()
                        .exhibitionId(item.getExhibitionId())
                        .exhibitionName(item.getExhibitionName())
                        .visitorCount(item.getCurrent().longValue())
                        .build())
                .collect(Collectors.toList());
    }
}
