package com.base.mums.guide.infrastructure.gateway;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.guide.domain.gateway.GuideAdmissionGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@Component
public class GuideAdmissionGatewayImpl implements GuideAdmissionGateway {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String ticketingUrl;
    private final String reservationUrl;

    public GuideAdmissionGatewayImpl(
            @Value("${ticketing.service.url:http://localhost:8084}") String ticketingUrl,
            @Value("${reservation.service.url:http://localhost:8083}") String reservationUrl) {
        this.ticketingUrl = ticketingUrl;
        this.reservationUrl = reservationUrl;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Long requireEligibleTicket(String ticketNo, Long userId, Long exhibitionId,
                                      LocalDate scheduleDate, LocalTime startTime, LocalTime endTime) {
        try {
            URI ticketUri = UriComponentsBuilder.fromHttpUrl(ticketingUrl)
                    .pathSegment("api", "ticket", "validate", ticketNo).build().toUri();
            Map<String, Object> ticket = restTemplate.getForObject(ticketUri, Map.class);
            if (ticket == null || !Boolean.TRUE.equals(ticket.get("valid"))) {
                throw invalid("门票不存在或已失效");
            }
            if (!"UNUSED".equals(String.valueOf(value(ticket, "verify_status", "verifyStatus")))) {
                throw invalid("只有未使用的门票可以预约讲解");
            }
            if (!userId.equals(number(ticket, "user_id", "userId"))) {
                throw invalid("该门票不属于当前用户");
            }
            if (!exhibitionId.equals(number(ticket, "exhibition_id", "exhibitionId"))) {
                throw invalid("门票与讲解所属展览不一致");
            }
            Long slotId = number(ticket, "slot_id", "slotId");
            Long ticketId = number(ticket, "ticket_id", "ticketId");
            if (slotId == null || ticketId == null) throw invalid("门票缺少入馆时段信息");

            URI slotsUri = UriComponentsBuilder.fromHttpUrl(reservationUrl)
                    .pathSegment("api", "timeslot", "exhibition", String.valueOf(exhibitionId)).build().toUri();
            Map<String, Object> response = restTemplate.getForObject(slotsUri, Map.class);
            List<Map<String, Object>> slots = response == null ? List.of()
                    : (List<Map<String, Object>>) response.getOrDefault("data", List.of());
            Map<String, Object> slot = slots.stream()
                    .filter(item -> slotId.equals(number(item, "id", "id")))
                    .findFirst().orElseThrow(() -> invalid("未找到门票对应的入馆时段"));

            LocalDate slotDate = LocalDate.parse(String.valueOf(value(slot, "slot_date", "slotDate")));
            LocalTime slotStart = LocalTime.parse(String.valueOf(value(slot, "start_time", "startTime")));
            LocalTime slotEnd = LocalTime.parse(String.valueOf(value(slot, "end_time", "endTime")));
            boolean covered = scheduleDate.equals(slotDate)
                    && !startTime.isBefore(slotStart) && !endTime.isAfter(slotEnd);
            if (!covered) throw invalid("讲解时间必须位于门票的入馆时段内");
            return ticketId;
        } catch (BusinessException exception) {
            throw exception;
        } catch (RestClientException | IllegalArgumentException exception) {
            throw new BusinessException(503, "门票与时段校验服务暂不可用");
        }
    }

    private Object value(Map<String, Object> source, String snakeCase, String camelCase) {
        return source.containsKey(snakeCase) ? source.get(snakeCase) : source.get(camelCase);
    }

    private Long number(Map<String, Object> source, String snakeCase, String camelCase) {
        Object raw = value(source, snakeCase, camelCase);
        if (raw == null) return null;
        return raw instanceof Number number ? number.longValue() : Long.valueOf(String.valueOf(raw));
    }

    private BusinessException invalid(String message) {
        return new BusinessException(400, message);
    }
}
