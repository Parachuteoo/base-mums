package com.base.mums.reservation.infrastructure.persistence.converter;

import com.base.mums.reservation.domain.ticket.TicketPriceConfig;
import com.base.mums.reservation.infrastructure.persistence.po.TicketPriceConfigPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TicketPriceConfigConverter {

    TicketPriceConfigConverter INSTANCE = Mappers.getMapper(TicketPriceConfigConverter.class);

    TicketPriceConfig toDomain(TicketPriceConfigPO po);

    TicketPriceConfigPO toPO(TicketPriceConfig domain);

    List<TicketPriceConfig> toDomainList(List<TicketPriceConfigPO> poList);

    List<TicketPriceConfigPO> toPOList(List<TicketPriceConfig> domainList);
}
