package com.base.mums.ticketing.app.assembler;

import com.base.mums.ticketing.app.dto.OrderItemDTO;
import com.base.mums.ticketing.domain.order.OrderItem;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderItemAssembler {

    OrderItemDTO toDTO(OrderItem item);

    List<OrderItemDTO> toDTOList(List<OrderItem> items);
}
