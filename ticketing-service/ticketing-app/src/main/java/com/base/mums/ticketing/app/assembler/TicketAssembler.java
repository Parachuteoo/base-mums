package com.base.mums.ticketing.app.assembler;

import com.base.mums.ticketing.app.dto.TicketDTO;
import com.base.mums.ticketing.domain.ticket.Ticket;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TicketAssembler {

    @Mapping(target = "qrPayload", ignore = true)
    TicketDTO toDTO(Ticket ticket);

    List<TicketDTO> toDTOList(List<Ticket> tickets);
}
