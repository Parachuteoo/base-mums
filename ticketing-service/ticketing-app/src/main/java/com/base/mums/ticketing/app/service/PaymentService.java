package com.base.mums.ticketing.app.service;

import com.base.mums.ticketing.app.dto.*;
import com.base.mums.common.core.result.Result;

public interface PaymentService {
    OrderDTO createOrder(CreateOrderCommand cmd);
    OrderDTO payOrder(PayOrderCommand cmd);
    OrderDTO queryOrder(String orderNo);
    OrderDTO refundOrder(RefundCommand cmd);
    PageResult<OrderDTO> findOrderPage(OrderPageQuery query);
    OrderDTO onsiteCreateOrder(CreateOrderCommand cmd);
    ReconciliationReportDTO reconcileDaily(String date);
}
