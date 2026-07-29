package com.base.mums.guide.infrastructure.gateway;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** 讲解服务访问票务服务的声明式客户端。 */
@FeignClient(name = "ticketing-service", contextId = "guideTicketingFeignClient")
public interface GuideTicketingFeignClient {

    @GetMapping("/api/ticket/validate/{ticketNo}")
    TicketValidation validate(@PathVariable("ticketNo") String ticketNo);

    record TicketValidation(boolean valid,
                            Long ticketId,
                            Long userId,
                            String ticketNo,
                            String ticketType,
                            String verifyStatus,
                            Long exhibitionId,
                            Long slotId) {
    }
}
