package com.base.mums.ticketing.infrastructure.gateway;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.common.core.result.ResultCode;
import com.base.mums.ticketing.domain.gateway.ReservationConfirmGateway;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReservationConfirmGatewayImpl implements ReservationConfirmGateway {

    private final ReservationFeignClient reservationFeignClient;

    @Override
    public void reserveReservation(Long slotId, Long userId, int quantity) {
        ReservationFeignClient.ReserveRequest request =
                new ReservationFeignClient.ReserveRequest(slotId, userId, quantity, null);
        ReservationFeignClient.ApiResponse<ReservationFeignClient.ReserveResult> response =
                invoke(() -> reservationFeignClient.reserve(request), "预约服务暂不可用");
        ReservationFeignClient.ReserveResult result = response.data();
        if (!isSuccessful(response) || result == null || !result.success()) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(),
                    responseMessage(response, result == null ? null : result.message(), "该时段余票不足"));
        }
    }

    @Override
    public void confirmReservation(Long slotId, int quantity) {
        ReservationFeignClient.ApiResponse<Void> response = invoke(
                () -> reservationFeignClient.confirm(slotId, quantity), "预约确认服务暂不可用");
        requireSuccessful(response, "预约确认失败");
    }

    @Override
    public void cancelReservation(Long slotId, int quantity) {
        ReservationFeignClient.ApiResponse<ReservationFeignClient.ReserveResult> response = invoke(
                () -> reservationFeignClient.cancel(slotId, quantity), "预约取消服务暂不可用");
        requireSuccessful(response, "预约取消失败");
    }

    private void requireSuccessful(ReservationFeignClient.ApiResponse<?> response, String fallbackMessage) {
        if (!isSuccessful(response)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(),
                    responseMessage(response, null, fallbackMessage));
        }
    }

    private boolean isSuccessful(ReservationFeignClient.ApiResponse<?> response) {
        return response != null
                && response.code() != null
                && response.code() == ResultCode.SUCCESS.getCode();
    }

    private String responseMessage(ReservationFeignClient.ApiResponse<?> response,
                                   String dataMessage,
                                   String fallbackMessage) {
        if (response != null && response.message() != null && !response.message().isBlank()
                && !ResultCode.SUCCESS.getMessage().equals(response.message())) {
            return response.message();
        }
        if (dataMessage != null && !dataMessage.isBlank()) {
            return dataMessage;
        }
        return fallbackMessage;
    }

    private <T> T invoke(Supplier<T> invocation, String fallbackMessage) {
        try {
            return invocation.get();
        } catch (FeignException exception) {
            log.warn("调用 reservation-service 失败: status={}, message={}",
                    exception.status(), exception.getMessage());
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), fallbackMessage);
        }
    }
}
