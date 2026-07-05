package com.base.mums.ticketing.infrastructure.persistence.converter;

import com.base.mums.ticketing.domain.order.OrderItem;
import com.base.mums.ticketing.infrastructure.persistence.po.OrderItemPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderItemConverter {
    OrderItemConverter INSTANCE = Mappers.getMapper(OrderItemConverter.class);
    OrderItem toDomain(OrderItemPO po);
    OrderItemPO toPO(OrderItem domain);
    List<OrderItem> toDomainList(List<OrderItemPO> poList);
    List<OrderItemPO> toPOList(List<OrderItem> domainList);
}
