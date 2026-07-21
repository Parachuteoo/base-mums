package com.base.mums.ticketing.domain.order;

import java.util.List;
import java.util.Optional;

public interface PaymentOrderRepository {

    PaymentOrder save(PaymentOrder order);

    Optional<PaymentOrder> findById(Long id);

    Optional<PaymentOrder> findByOrderNo(String orderNo);

    List<PaymentOrder> findByUserId(Long userId, Long pageNum, Long pageSize);

    long countByUserId(Long userId);

    List<PaymentOrder> findPage(Long userId, String orderStatus, String startDate, String endDate,
                                String keyword, Long pageNum, Long pageSize);

    long countPage(Long userId, String orderStatus, String startDate, String endDate, String keyword);

    int updateStatus(Long id, String orderStatus);

    int updatePaid(PaymentOrder order);

    /** 对账：查询某日所有订单 */
    List<PaymentOrder> findByDate(String date);
}
