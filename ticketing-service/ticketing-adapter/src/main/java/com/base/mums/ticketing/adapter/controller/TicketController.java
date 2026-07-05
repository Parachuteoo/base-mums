package com.base.mums.ticketing.adapter.controller;

import com.base.mums.common.core.result.Result;
import com.base.mums.ticketing.app.dto.TicketDTO;
import com.base.mums.ticketing.domain.ticket.Ticket;
import com.base.mums.ticketing.domain.ticket.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ticket")
public class TicketController {

    private final TicketRepository ticketRepository;

    @GetMapping("/by-order/{orderNo}")
    public Result<List<TicketDTO>> byOrder(@PathVariable String orderNo) {
        List<Ticket> tickets = ticketRepository.findByOrderNo(orderNo);
        return Result.ok(tickets.stream().map(t -> TicketDTO.builder()
                .id(t.getId()).ticketNo(t.getTicketNo()).ticketType(t.getTicketType())
                .price(t.getPrice()).verifyStatus(t.getVerifyStatus()).verifyTime(t.getVerifyTime())
                .build()).collect(Collectors.toList()));
    }

    @GetMapping("/my-tickets")
    public Result<List<TicketDTO>> myTickets(@RequestHeader("X-User-Id") Long userId) {
        List<Ticket> tickets = ticketRepository.findByUserId(userId);
        return Result.ok(tickets.stream().map(t -> TicketDTO.builder()
                .id(t.getId()).ticketNo(t.getTicketNo()).ticketType(t.getTicketType())
                .price(t.getPrice()).verifyStatus(t.getVerifyStatus()).verifyTime(t.getVerifyTime())
                .build()).collect(Collectors.toList()));
    }
}
