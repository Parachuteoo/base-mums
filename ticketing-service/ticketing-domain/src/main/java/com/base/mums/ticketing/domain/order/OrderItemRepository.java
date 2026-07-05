package com.base.mums.ticketing.domain.order;

import java.util.List;
import java.util.Optional;

public interface OrderItemRepository {

    OrderItem save(OrderItem item);

    Optional<OrderItem> findById(Long id);

    List<OrderItem> findByOrderId(Long orderId);

    List<OrderItem> findByOrderNo(String orderNo);

    void batchSave(List<OrderItem> items);
}
