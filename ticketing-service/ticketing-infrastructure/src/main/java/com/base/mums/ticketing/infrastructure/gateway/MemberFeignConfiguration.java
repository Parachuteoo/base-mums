package com.base.mums.ticketing.infrastructure.gateway;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;

/** 仅供会员服务 Feign 客户端使用，透传当前请求的登录凭证。 */
public class MemberFeignConfiguration {

    @Bean
    public RequestInterceptor memberAuthorizationInterceptor() {
        return template -> {
            String authorization = ForwardedAuthHeaders.current()
                    .getFirst(HttpHeaders.AUTHORIZATION);
            if (authorization != null && !authorization.isBlank()) {
                template.header(HttpHeaders.AUTHORIZATION, authorization);
            }
        };
    }
}
