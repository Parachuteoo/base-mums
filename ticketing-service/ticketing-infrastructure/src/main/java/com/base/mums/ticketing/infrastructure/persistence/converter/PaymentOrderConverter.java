package com.base.mums.ticketing.infrastructure.persistence.converter;

import com.base.mums.ticketing.domain.order.PaymentOrder;
import com.base.mums.ticketing.infrastructure.persistence.po.PaymentOrderPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PaymentOrderConverter {
    PaymentOrderConverter INSTANCE = Mappers.getMapper(PaymentOrderConverter.class);
    PaymentOrder toDomain(PaymentOrderPO po);
    PaymentOrderPO toPO(PaymentOrder domain);
    List<PaymentOrder> toDomainList(List<PaymentOrderPO> poList);
}
