package com.base.mums.ticketing.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.mums.ticketing.domain.order.PaymentOrder;
import com.base.mums.ticketing.domain.order.PaymentOrderRepository;
import com.base.mums.ticketing.infrastructure.persistence.converter.PaymentOrderConverter;
import com.base.mums.ticketing.infrastructure.persistence.mapper.PaymentOrderMapper;
import com.base.mums.ticketing.infrastructure.persistence.po.PaymentOrderPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PaymentOrderRepositoryImpl implements PaymentOrderRepository {

    private final PaymentOrderMapper mapper;
    private final PaymentOrderConverter converter;

    @Override
    public PaymentOrder save(PaymentOrder order) {
        PaymentOrderPO po = converter.toPO(order);
        if (po.getId() == null) { mapper.insert(po); po = mapper.selectById(po.getId()); } else { mapper.updateById(po); }
        return converter.toDomain(po);
    }

    @Override
    public Optional<PaymentOrder> findById(Long id) {
        return Optional.ofNullable(converter.toDomain(mapper.selectById(id)));
    }

    @Override
    public Optional<PaymentOrder> findByOrderNo(String orderNo) {
        LambdaQueryWrapper<PaymentOrderPO> w = new LambdaQueryWrapper<>();
        w.eq(PaymentOrderPO::getOrderNo, orderNo);
        return Optional.ofNullable(converter.toDomain(mapper.selectOne(w)));
    }

    @Override
    public List<PaymentOrder> findByUserId(Long userId, Long pageNum, Long pageSize) {
        LambdaQueryWrapper<PaymentOrderPO> w = new LambdaQueryWrapper<>();
        w.eq(PaymentOrderPO::getUserId, userId).orderByDesc(PaymentOrderPO::getCreateTime);
        Page<PaymentOrderPO> page = new Page<>(pageNum, pageSize);
        return converter.toDomainList(mapper.selectPage(page, w).getRecords());
    }

    @Override
    public long countByUserId(Long userId) {
        LambdaQueryWrapper<PaymentOrderPO> w = new LambdaQueryWrapper<>();
        w.eq(PaymentOrderPO::getUserId, userId);
        return mapper.selectCount(w);
    }

    @Override
    public List<PaymentOrder> findPage(Long userId, String orderStatus, String startDate, String endDate,
                                       String keyword, Long pageNum, Long pageSize) {
        LambdaQueryWrapper<PaymentOrderPO> w = new LambdaQueryWrapper<>();
        if (userId != null) w.eq(PaymentOrderPO::getUserId, userId);
        if (orderStatus != null && !orderStatus.isEmpty()) w.eq(PaymentOrderPO::getOrderStatus, orderStatus);
        if (keyword != null && !keyword.isEmpty()) w.and(w2 -> w2.like(PaymentOrderPO::getOrderNo, keyword));
        if (startDate != null && !startDate.isEmpty()) w.ge(PaymentOrderPO::getCreateTime, startDate + " 00:00:00");
        if (endDate != null && !endDate.isEmpty()) w.le(PaymentOrderPO::getCreateTime, endDate + " 23:59:59");
        w.orderByDesc(PaymentOrderPO::getCreateTime);
        Page<PaymentOrderPO> page = new Page<>(pageNum, pageSize);
        return converter.toDomainList(mapper.selectPage(page, w).getRecords());
    }

    @Override
    public long countPage(Long userId, String orderStatus, String startDate, String endDate, String keyword) {
        LambdaQueryWrapper<PaymentOrderPO> w = new LambdaQueryWrapper<>();
        if (userId != null) w.eq(PaymentOrderPO::getUserId, userId);
        if (orderStatus != null && !orderStatus.isEmpty()) w.eq(PaymentOrderPO::getOrderStatus, orderStatus);
        if (keyword != null && !keyword.isEmpty()) w.and(w2 -> w2.like(PaymentOrderPO::getOrderNo, keyword));
        if (startDate != null && !startDate.isEmpty()) w.ge(PaymentOrderPO::getCreateTime, startDate + " 00:00:00");
        if (endDate != null && !endDate.isEmpty()) w.le(PaymentOrderPO::getCreateTime, endDate + " 23:59:59");
        return mapper.selectCount(w);
    }

    @Override
    public int updateStatus(Long id, String orderStatus) {
        PaymentOrderPO po = new PaymentOrderPO();
        po.setId(id); po.setOrderStatus(orderStatus);
        return mapper.updateById(po);
    }

    @Override
    public int updatePaid(PaymentOrder order) {
        return mapper.updateById(converter.toPO(order));
    }

    @Override
    public List<PaymentOrder> findByDate(String date) {
        LambdaQueryWrapper<PaymentOrderPO> w = new LambdaQueryWrapper<>();
        w.ge(PaymentOrderPO::getCreateTime, date + " 00:00:00").le(PaymentOrderPO::getCreateTime, date + " 23:59:59");
        return converter.toDomainList(mapper.selectList(w));
    }
}
