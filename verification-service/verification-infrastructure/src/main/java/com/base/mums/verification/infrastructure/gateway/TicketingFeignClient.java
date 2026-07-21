package com.base.mums.verification.infrastructure.gateway;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "ticketing-service")
public interface TicketingFeignClient {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    class TicketValidateDTO {
        private boolean valid;
        private Long ticketId;
        private Long userId;
        private String ticketNo;
        private String ticketType;
        private String verifyStatus;
        private Long exhibitionId;
        private Long slotId;
    }

    @GetMapping("/api/ticket/validate/{ticketNo}")
    TicketValidateDTO validateTicket(@PathVariable("ticketNo") String ticketNo);

    @PostMapping("/api/ticket/verify/{ticketNo}")
    boolean markVerified(@PathVariable("ticketNo") String ticketNo,
                         @RequestParam("deviceId") String deviceId);
}
