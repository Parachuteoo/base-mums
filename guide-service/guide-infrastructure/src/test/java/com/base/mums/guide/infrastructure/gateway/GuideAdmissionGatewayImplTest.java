package com.base.mums.guide.infrastructure.gateway;

import com.base.mums.common.core.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GuideAdmissionGatewayImplTest {

    @Mock
    private GuideTicketingFeignClient ticketingClient;
    @Mock
    private GuideReservationFeignClient reservationClient;

    @Test
    void validatesTicketOwnershipAndAdmissionSlotThroughFeign() {
        GuideAdmissionGatewayImpl gateway = new GuideAdmissionGatewayImpl(ticketingClient, reservationClient);
        LocalDate date = LocalDate.of(2026, 7, 28);
        when(ticketingClient.validate("TKT-1"))
                .thenReturn(new GuideTicketingFeignClient.TicketValidation(
                        true, 9L, 2L, "TKT-1", "ADULT", "UNUSED", 3L, 4L));
        when(reservationClient.findByExhibition(3L))
                .thenReturn(new GuideReservationFeignClient.ApiResponse<>(
                        200, "成功",
                        List.of(new GuideReservationFeignClient.TimeSlot(
                                4L, 3L, date, LocalTime.of(9, 0), LocalTime.of(12, 0),
                                100, 10, 90, 1, false)),
                        System.currentTimeMillis()));

        Long ticketId = gateway.requireEligibleTicket(
                "TKT-1", 2L, 3L, date, LocalTime.of(10, 0), LocalTime.of(11, 0));

        assertThat(ticketId).isEqualTo(9L);
    }

    @Test
    void rejectsTicketFromAnotherUserBeforeLoadingTimeSlots() {
        GuideAdmissionGatewayImpl gateway = new GuideAdmissionGatewayImpl(ticketingClient, reservationClient);
        when(ticketingClient.validate("TKT-1"))
                .thenReturn(new GuideTicketingFeignClient.TicketValidation(
                        true, 9L, 99L, "TKT-1", "ADULT", "UNUSED", 3L, 4L));

        assertThatThrownBy(() -> gateway.requireEligibleTicket(
                "TKT-1", 2L, 3L, LocalDate.of(2026, 7, 28),
                LocalTime.of(10, 0), LocalTime.of(11, 0)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("不属于当前用户");
    }
}
