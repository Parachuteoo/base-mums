package com.base.mums.ticketing.infrastructure.gateway;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;

/** 只作用于 {@link ReservationFeignClient} 的 Feign 配置。 */
public class ReservationFeignConfiguration {

    @Bean
    public RequestInterceptor reservationAuthorizationInterceptor() {
        return requestTemplate -> {
            String authorization = ForwardedAuthHeaders.current()
                    .getFirst(HttpHeaders.AUTHORIZATION);
            if (authorization != null && !authorization.isBlank()) {
                requestTemplate.header(HttpHeaders.AUTHORIZATION, authorization);
            }
        };
    }
}
