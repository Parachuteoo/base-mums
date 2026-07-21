package com.base.mums.ticketing.app.assembler;

import com.base.mums.ticketing.app.dto.CreateOrderCommand;
import com.base.mums.ticketing.app.dto.OrderDTO;
import com.base.mums.ticketing.domain.order.PaymentOrder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PaymentOrderAssembler {

    PaymentOrder toDomain(CreateOrderCommand cmd);

    @Mapping(target = "items", ignore = true)
    @Mapping(target = "tickets", ignore = true)
    @Mapping(target = "refundRequests", ignore = true)
    OrderDTO toDTO(PaymentOrder order);

    List<OrderDTO> toDTOList(List<PaymentOrder> orders);
}
