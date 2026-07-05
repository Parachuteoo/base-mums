package com.base.mums.verification.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.mums.verification.domain.verify.VerifyRecord;
import com.base.mums.verification.domain.verify.VerifyRecordRepository;
import com.base.mums.verification.infrastructure.persistence.converter.VerifyRecordConverter;
import com.base.mums.verification.infrastructure.persistence.mapper.VerifyRecordMapper;
import com.base.mums.verification.infrastructure.persistence.po.VerifyRecordPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class VerifyRecordRepositoryImpl implements VerifyRecordRepository {

    private final VerifyRecordMapper mapper;
    private final VerifyRecordConverter converter;

    @Override
    public VerifyRecord save(VerifyRecord record) {
        VerifyRecordPO po = converter.toPO(record);
        mapper.insert(po);
        return converter.toDomain(po);
    }

    @Override public List<VerifyRecord> findByTicketNo(String ticketNo) {
        LambdaQueryWrapper<VerifyRecordPO> w = new LambdaQueryWrapper<>();
        w.eq(VerifyRecordPO::getTicketNo, ticketNo).orderByDesc(VerifyRecordPO::getCreateTime);
        return converter.toDomainList(mapper.selectList(w));
    }

    @Override public List<VerifyRecord> findByDeviceIdAndDate(String deviceId, String date) {
        LambdaQueryWrapper<VerifyRecordPO> w = new LambdaQueryWrapper<>();
        w.eq(VerifyRecordPO::getDeviceId, deviceId)
         .ge(VerifyRecordPO::getCreateTime, date + " 00:00:00")
         .le(VerifyRecordPO::getCreateTime, date + " 23:59:59");
        return converter.toDomainList(mapper.selectList(w));
    }

    @Override public long countByDate(String date) {
        LambdaQueryWrapper<VerifyRecordPO> w = new LambdaQueryWrapper<>();
        w.ge(VerifyRecordPO::getCreateTime, date + " 00:00:00")
         .le(VerifyRecordPO::getCreateTime, date + " 23:59:59");
        return mapper.selectCount(w);
    }
}
