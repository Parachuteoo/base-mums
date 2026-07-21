package com.base.mums.ticketing.adapter.controller;

import com.base.mums.ticketing.adapter.dto.TicketValidateDTO;
import com.base.mums.ticketing.domain.ticket.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class TicketFeignController {

    private final TicketRepository ticketRepository;

    @GetMapping("/api/ticket/validate/{ticketNo}")
    public TicketValidateDTO validate(@PathVariable String ticketNo) {
        return ticketRepository.findByTicketNo(ticketNo)
                .map(t -> TicketValidateDTO.builder()
                        .valid(true)
                        .ticketId(t.getId())
                        .userId(t.getUserId())
                        .ticketNo(t.getTicketNo())
                        .ticketType(t.getTicketType())
                        .verifyStatus(t.getVerifyStatus())
                        .exhibitionId(t.getExhibitionId())
                        .slotId(t.getSlotId())
                        .build())
                .orElse(TicketValidateDTO.builder().valid(false).ticketNo(ticketNo).build());
    }

    @PostMapping("/api/ticket/verify/{ticketNo}")
    public boolean markVerified(@PathVariable String ticketNo,
                                @RequestParam String deviceId) {
        return ticketRepository.markVerifiedIfUnused(ticketNo, deviceId);
    }
}
