package com.base.mums.ticketing.infrastructure.persistence.converter;

import com.base.mums.ticketing.domain.ticket.Ticket;
import com.base.mums.ticketing.infrastructure.persistence.po.TicketPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TicketConverter {
    TicketConverter INSTANCE = Mappers.getMapper(TicketConverter.class);
    Ticket toDomain(TicketPO po);
    TicketPO toPO(Ticket domain);
    List<Ticket> toDomainList(List<TicketPO> poList);
    List<TicketPO> toPOList(List<Ticket> domainList);
}
