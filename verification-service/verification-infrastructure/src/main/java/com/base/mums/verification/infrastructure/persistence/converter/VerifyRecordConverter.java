package com.base.mums.verification.infrastructure.persistence.converter;

import com.base.mums.verification.domain.verify.VerifyRecord;
import com.base.mums.verification.infrastructure.persistence.po.VerifyRecordPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface VerifyRecordConverter {
    VerifyRecordConverter INSTANCE = Mappers.getMapper(VerifyRecordConverter.class);
    VerifyRecord toDomain(VerifyRecordPO po);
    VerifyRecordPO toPO(VerifyRecord domain);
    List<VerifyRecord> toDomainList(List<VerifyRecordPO> poList);
}
