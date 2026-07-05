package com.base.mums.ticketing.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.mums.ticketing.domain.order.OrderItem;
import com.base.mums.ticketing.domain.order.OrderItemRepository;
import com.base.mums.ticketing.infrastructure.persistence.converter.OrderItemConverter;
import com.base.mums.ticketing.infrastructure.persistence.mapper.OrderItemMapper;
import com.base.mums.ticketing.infrastructure.persistence.po.OrderItemPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class OrderItemRepositoryImpl implements OrderItemRepository {

    private final OrderItemMapper mapper;
    private final OrderItemConverter converter;

    @Override
    public OrderItem save(OrderItem item) {
        OrderItemPO po = converter.toPO(item);
        if (po.getId() == null) { mapper.insert(po); } else { mapper.updateById(po); }
        return converter.toDomain(po);
    }

    @Override public Optional<OrderItem> findById(Long id) {
        return Optional.ofNullable(converter.toDomain(mapper.selectById(id)));
    }

    @Override public List<OrderItem> findByOrderId(Long orderId) {
        LambdaQueryWrapper<OrderItemPO> w = new LambdaQueryWrapper<>();
        w.eq(OrderItemPO::getOrderId, orderId);
        return converter.toDomainList(mapper.selectList(w));
    }

    @Override public List<OrderItem> findByOrderNo(String orderNo) {
        LambdaQueryWrapper<OrderItemPO> w = new LambdaQueryWrapper<>();
        w.eq(OrderItemPO::getOrderNo, orderNo);
        return converter.toDomainList(mapper.selectList(w));
    }

    @Override public void batchSave(List<OrderItem> items) {
        if (items != null && !items.isEmpty()) {
            List<OrderItemPO> poList = converter.toPOList(items);
            mapper.batchInsert(poList);
        }
    }
}
