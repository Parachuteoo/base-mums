package com.base.mums.ticketing.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.mums.ticketing.domain.refund.RefundRecord;
import com.base.mums.ticketing.domain.refund.RefundRecordRepository;
import com.base.mums.ticketing.infrastructure.persistence.converter.RefundRecordConverter;
import com.base.mums.ticketing.infrastructure.persistence.mapper.RefundRecordMapper;
import com.base.mums.ticketing.infrastructure.persistence.po.RefundRecordPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RefundRecordRepositoryImpl implements RefundRecordRepository {

    private final RefundRecordMapper mapper;
    private final RefundRecordConverter converter;

    @Override
    public RefundRecord save(RefundRecord record) {
        RefundRecordPO po = converter.toPO(record);
        if (po.getId() == null) { mapper.insert(po); } else { mapper.updateById(po); }
        return converter.toDomain(po);
    }

    @Override public Optional<RefundRecord> findById(Long id) {
        return Optional.ofNullable(converter.toDomain(mapper.selectById(id)));
    }

    @Override public List<RefundRecord> findByOrderId(Long orderId) {
        LambdaQueryWrapper<RefundRecordPO> w = new LambdaQueryWrapper<>();
        w.eq(RefundRecordPO::getOrderId, orderId).orderByDesc(RefundRecordPO::getCreateTime);
        return converter.toDomainList(mapper.selectList(w));
    }
}
