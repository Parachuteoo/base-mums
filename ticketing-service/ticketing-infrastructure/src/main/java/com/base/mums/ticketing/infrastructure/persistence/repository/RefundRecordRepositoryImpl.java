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

    @Override public Optional<RefundRecord> findByIdForUpdate(Long id) {
        LambdaQueryWrapper<RefundRecordPO> w = new LambdaQueryWrapper<>();
        w.eq(RefundRecordPO::getId, id).last("FOR UPDATE");
        return Optional.ofNullable(converter.toDomain(mapper.selectOne(w)));
    }

    @Override public List<RefundRecord> findByOrderId(Long orderId) {
        LambdaQueryWrapper<RefundRecordPO> w = new LambdaQueryWrapper<>();
        w.eq(RefundRecordPO::getOrderId, orderId).orderByDesc(RefundRecordPO::getCreateTime);
        return converter.toDomainList(mapper.selectList(w));
    }

    @Override public boolean existsPendingByOrderId(Long orderId) {
        LambdaQueryWrapper<RefundRecordPO> w = new LambdaQueryWrapper<>();
        w.eq(RefundRecordPO::getOrderId, orderId).eq(RefundRecordPO::getRefundStatus, "PENDING");
        return mapper.selectCount(w) > 0;
    }

    @Override public long countPage(String status, String keyword) {
        return mapper.selectCount(pageWrapper(status, keyword));
    }

    @Override public List<RefundRecord> findPage(String status, String keyword, long pageNum, long pageSize) {
        LambdaQueryWrapper<RefundRecordPO> w = pageWrapper(status, keyword);
        w.orderByDesc(RefundRecordPO::getCreateTime)
                .last("LIMIT " + Math.max(0, (pageNum - 1) * pageSize) + "," + pageSize);
        return converter.toDomainList(mapper.selectList(w));
    }

    private LambdaQueryWrapper<RefundRecordPO> pageWrapper(String status, String keyword) {
        LambdaQueryWrapper<RefundRecordPO> w = new LambdaQueryWrapper<>();
        if (status != null && !status.isBlank()) {
            w.eq(RefundRecordPO::getRefundStatus, status);
        }
        if (keyword != null && !keyword.isBlank()) {
            w.and(q -> q.like(RefundRecordPO::getOrderNo, keyword)
                    .or().like(RefundRecordPO::getRefundReason, keyword));
        }
        return w;
    }
}
