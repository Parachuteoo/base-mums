package com.base.mums.ticketing.infrastructure.gateway;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FeignGatewayContractTest {

    @Mock
    private ReservationFeignClient reservationClient;
    @Mock
    private MemberFeignClient memberClient;

    @Test
    void ticketPriceGatewaySelectsEnabledTypedPrice() {
        TicketPriceGatewayImpl gateway = new TicketPriceGatewayImpl(reservationClient);
        when(reservationClient.findTicketPrices(3L))
                .thenReturn(new ReservationFeignClient.ApiResponse<>(
                        200, "成功",
                        List.of(
                                new ReservationFeignClient.TicketPrice(
                                        1L, 3L, "ADULT", new BigDecimal("60.00"), "成人票", 1),
                                new ReservationFeignClient.TicketPrice(
                                        2L, 3L, "STUDENT", new BigDecimal("30.00"), "学生票", 0)),
                        System.currentTimeMillis()));

        assertThat(gateway.getPrice(3L, "ADULT")).isEqualByComparingTo("60.00");
    }

    @Test
    void pointsGatewayUsesCamelCaseFeignContract() {
        MemberPointsGatewayImpl gateway = new MemberPointsGatewayImpl(memberClient);
        when(memberClient.earnPoints(org.mockito.ArgumentMatchers.any()))
                .thenReturn(new MemberFeignClient.ApiResponse<>(
                        200, "成功", null, System.currentTimeMillis()));

        gateway.earn(8L, new BigDecimal("19.90"), "ORDER-1");

        ArgumentCaptor<MemberFeignClient.PointsMutationRequest> captor =
                ArgumentCaptor.forClass(MemberFeignClient.PointsMutationRequest.class);
        verify(memberClient).earnPoints(captor.capture());
        assertThat(captor.getValue().userId()).isEqualTo(8L);
        assertThat(captor.getValue().points()).isEqualTo(19);
        assertThat(captor.getValue().refId()).isEqualTo("ORDER-1");
    }

    @Test
    void couponGatewayUsesTypedRequestAndDiscount() {
        CouponGatewayImpl gateway = new CouponGatewayImpl(memberClient);
        when(memberClient.useCoupon(org.mockito.ArgumentMatchers.any()))
                .thenReturn(new MemberFeignClient.ApiResponse<>(
                        200, "成功",
                        new MemberFeignClient.CouponUseResult(
                                "CP-1", "新客券", new BigDecimal("20.00")),
                        System.currentTimeMillis()));

        BigDecimal discount = gateway.useCoupon(8L, "CP-1", "ORDER-1", new BigDecimal("100"));

        ArgumentCaptor<MemberFeignClient.CouponMutationRequest> captor =
                ArgumentCaptor.forClass(MemberFeignClient.CouponMutationRequest.class);
        verify(memberClient).useCoupon(captor.capture());
        assertThat(captor.getValue().userId()).isEqualTo(8L);
        assertThat(captor.getValue().couponCode()).isEqualTo("CP-1");
        assertThat(discount).isEqualByComparingTo("20.00");
    }
}
