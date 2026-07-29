package com.base.mums.ticketing.infrastructure.gateway;

import com.base.mums.common.core.exception.BusinessException;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Collection;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationConfirmGatewayImplTest {

    private static final String TOKEN = "Bearer regression-token";

    @Mock
    private ReservationFeignClient reservationFeignClient;

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void delegatesReservationToFeignUsingCamelCaseContract() {
        ReservationConfirmGatewayImpl gateway = new ReservationConfirmGatewayImpl(reservationFeignClient);
        when(reservationFeignClient.reserve(org.mockito.ArgumentMatchers.any()))
                .thenReturn(new ReservationFeignClient.ApiResponse<>(
                        200, "成功",
                        new ReservationFeignClient.ReserveResult(true, 11L, 2, "预扣成功", 8),
                        System.currentTimeMillis()));

        gateway.reserveReservation(11L, 22L, 2);

        ArgumentCaptor<ReservationFeignClient.ReserveRequest> captor =
                ArgumentCaptor.forClass(ReservationFeignClient.ReserveRequest.class);
        verify(reservationFeignClient).reserve(captor.capture());
        assertThat(captor.getValue().slotId()).isEqualTo(11L);
        assertThat(captor.getValue().userId()).isEqualTo(22L);
        assertThat(captor.getValue().quantity()).isEqualTo(2);
    }

    @Test
    void translatesReservationBusinessFailure() {
        ReservationConfirmGatewayImpl gateway = new ReservationConfirmGatewayImpl(reservationFeignClient);
        when(reservationFeignClient.reserve(org.mockito.ArgumentMatchers.any()))
                .thenReturn(new ReservationFeignClient.ApiResponse<>(
                        400, "该时段余票不足", null, System.currentTimeMillis()));

        assertThatThrownBy(() -> gateway.reserveReservation(11L, 22L, 2))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("该时段余票不足");
    }

    @Test
    void delegatesConfirmAndCancelToFeign() {
        ReservationConfirmGatewayImpl gateway = new ReservationConfirmGatewayImpl(reservationFeignClient);
        when(reservationFeignClient.confirm(11L, 2))
                .thenReturn(new ReservationFeignClient.ApiResponse<>(
                        200, "成功", null, System.currentTimeMillis()));
        when(reservationFeignClient.cancel(11L, 2))
                .thenReturn(new ReservationFeignClient.ApiResponse<>(
                        200, "成功",
                        new ReservationFeignClient.ReserveResult(true, 11L, 2, "已取消", 10),
                        System.currentTimeMillis()));

        gateway.confirmReservation(11L, 2);
        gateway.cancelReservation(11L, 2);

        verify(reservationFeignClient).confirm(11L, 2);
        verify(reservationFeignClient).cancel(11L, 2);
    }

    @Test
    void feignInterceptorForwardsCurrentAuthorizationHeader() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HttpHeaders.AUTHORIZATION, TOKEN);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        RequestTemplate template = new RequestTemplate();
        RequestInterceptor interceptor = new ReservationFeignConfiguration()
                .reservationAuthorizationInterceptor();

        interceptor.apply(template);

        Collection<String> authorization = template.headers().get(HttpHeaders.AUTHORIZATION);
        assertThat(authorization).containsExactly(TOKEN);
    }
}
