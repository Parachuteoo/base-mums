package com.base.mums.ticketing.infrastructure.persistence.converter;

import com.base.mums.ticketing.domain.refund.RefundRecord;
import com.base.mums.ticketing.infrastructure.persistence.po.RefundRecordPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RefundRecordConverter {
    RefundRecordConverter INSTANCE = Mappers.getMapper(RefundRecordConverter.class);
    RefundRecord toDomain(RefundRecordPO po);
    RefundRecordPO toPO(RefundRecord domain);
    List<RefundRecord> toDomainList(List<RefundRecordPO> poList);
}
