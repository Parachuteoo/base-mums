package com.base.mums.guide.infrastructure.gateway;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.guide.domain.gateway.GuideAdmissionGateway;
import feign.FeignException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
public class GuideAdmissionGatewayImpl implements GuideAdmissionGateway {

    private final GuideTicketingFeignClient ticketingClient;
    private final GuideReservationFeignClient reservationClient;

    public GuideAdmissionGatewayImpl(GuideTicketingFeignClient ticketingClient,
                                     GuideReservationFeignClient reservationClient) {
        this.ticketingClient = ticketingClient;
        this.reservationClient = reservationClient;
    }

    @Override
    public Long requireEligibleTicket(String ticketNo, Long userId, Long exhibitionId,
                                      LocalDate scheduleDate, LocalTime startTime, LocalTime endTime) {
        try {
            GuideTicketingFeignClient.TicketValidation ticket = ticketingClient.validate(ticketNo);
            if (ticket == null || !ticket.valid()) {
                throw invalid("门票不存在或已失效");
            }
            if (!"UNUSED".equals(ticket.verifyStatus())) {
                throw invalid("只有未使用的门票可以预约讲解");
            }
            if (!userId.equals(ticket.userId())) {
                throw invalid("该门票不属于当前用户");
            }
            if (!exhibitionId.equals(ticket.exhibitionId())) {
                throw invalid("门票与讲解所属展览不一致");
            }
            if (ticket.slotId() == null || ticket.ticketId() == null) {
                throw invalid("门票缺少入馆时段信息");
            }

            GuideReservationFeignClient.ApiResponse<List<GuideReservationFeignClient.TimeSlot>> response =
                    reservationClient.findByExhibition(exhibitionId);
            if (response == null || response.code() == null || response.code() != 200) {
                throw unavailable(response == null ? null : response.message());
            }
            List<GuideReservationFeignClient.TimeSlot> slots =
                    response.data() == null ? List.of() : response.data();
            GuideReservationFeignClient.TimeSlot slot = slots.stream()
                    .filter(item -> ticket.slotId().equals(item.id()))
                    .findFirst()
                    .orElseThrow(() -> invalid("未找到门票对应的入馆时段"));

            boolean covered = scheduleDate.equals(slot.slotDate())
                    && !startTime.isBefore(slot.startTime())
                    && !endTime.isAfter(slot.endTime());
            if (!covered) {
                throw invalid("讲解时间必须位于门票的入馆时段内");
            }
            return ticket.ticketId();
        } catch (BusinessException exception) {
            throw exception;
        } catch (FeignException | IllegalArgumentException exception) {
            throw unavailable(null);
        }
    }

    private BusinessException invalid(String message) {
        return new BusinessException(400, message);
    }

    private BusinessException unavailable(String remoteMessage) {
        String message = remoteMessage == null || remoteMessage.isBlank()
                ? "门票与时段校验服务暂不可用"
                : remoteMessage;
        return new BusinessException(503, message);
    }
}
