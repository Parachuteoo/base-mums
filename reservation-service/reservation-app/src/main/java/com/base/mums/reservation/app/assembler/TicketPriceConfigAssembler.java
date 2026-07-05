package com.base.mums.reservation.app.assembler;

import com.base.mums.reservation.app.dto.TicketPriceConfigCreateCommand;
import com.base.mums.reservation.app.dto.TicketPriceConfigDTO;
import com.base.mums.reservation.domain.ticket.TicketPriceConfig;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TicketPriceConfigAssembler {

    TicketPriceConfig toDomain(TicketPriceConfigCreateCommand cmd);

    TicketPriceConfigDTO toDTO(TicketPriceConfig config);

    List<TicketPriceConfigDTO> toDTOList(List<TicketPriceConfig> configs);
}
