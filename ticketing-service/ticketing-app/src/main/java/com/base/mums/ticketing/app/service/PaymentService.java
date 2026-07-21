package com.base.mums.ticketing.app.service;

import com.base.mums.ticketing.app.dto.*;
import com.base.mums.common.core.result.Result;

public interface PaymentService {
    OrderDTO createOrder(CreateOrderCommand cmd);
    OrderDTO payOrder(PayOrderCommand cmd);
    OrderDTO cancelOrder(CancelOrderCommand cmd);
    OrderDTO queryOrder(String orderNo);
    RefundRequestDTO submitRefundRequest(RefundCommand cmd);
    RefundRequestDTO approveRefundRequest(Long requestId, Long reviewerId, RefundReviewCommand cmd);
    RefundRequestDTO rejectRefundRequest(Long requestId, Long reviewerId, RefundReviewCommand cmd);
    PageResult<RefundRequestDTO> findRefundRequestPage(RefundPageQuery query);
    PageResult<OrderDTO> findOrderPage(OrderPageQuery query);
    OrderDTO onsiteCreateOrder(CreateOrderCommand cmd);
    ReconciliationReportDTO reconcileDaily(String date);
}
