package com.base.mums.ticketing.adapter.controller;

import com.base.mums.common.core.constant.GlobalConstants;
import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.common.core.result.Result;
import com.base.mums.ticketing.app.dto.*;
import com.base.mums.ticketing.app.service.PaymentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payment")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/order/create")
    public Result<OrderDTO> createOrder(@RequestBody @Valid CreateOrderCommand cmd, HttpServletRequest request) {
        cmd.setUserId(currentUserId(request));
        return Result.ok(paymentService.createOrder(cmd));
    }

    @PostMapping("/order/pay")
    public Result<OrderDTO> payOrder(@RequestBody @Valid PayOrderCommand cmd, HttpServletRequest request) {
        authorize(paymentService.queryOrder(cmd.getOrderNo()), request);
        return Result.ok(paymentService.payOrder(cmd));
    }

    @GetMapping("/order/{orderNo}")
    public Result<OrderDTO> queryOrder(@PathVariable String orderNo, HttpServletRequest request) {
        OrderDTO order = paymentService.queryOrder(orderNo);
        authorize(order, request);
        return Result.ok(order);
    }

    @PostMapping("/order/cancel")
    public Result<OrderDTO> cancelOrder(@RequestBody @Valid CancelOrderCommand cmd, HttpServletRequest request) {
        authorize(paymentService.queryOrder(cmd.getOrderNo()), request);
        return Result.ok(paymentService.cancelOrder(cmd));
    }

    @PostMapping("/order/refund")
    public Result<RefundRequestDTO> refundOrder(@RequestBody @Valid RefundCommand cmd, HttpServletRequest request) {
        authorize(paymentService.queryOrder(cmd.getOrderNo()), request);
        cmd.setApplicantId(currentUserId(request));
        return Result.ok(paymentService.submitRefundRequest(cmd));
    }

    @GetMapping("/refund/page")
    public Result<PageResult<RefundRequestDTO>> findRefundRequests(RefundPageQuery query,
                                                                   HttpServletRequest request) {
        requireAdmin(request);
        return Result.ok(paymentService.findRefundRequestPage(query));
    }

    @PostMapping("/refund/{requestId}/approve")
    public Result<RefundRequestDTO> approveRefund(@PathVariable Long requestId,
                                                  @RequestBody(required = false) RefundReviewCommand cmd,
                                                  HttpServletRequest request) {
        requireAdmin(request);
        return Result.ok(paymentService.approveRefundRequest(
                requestId, currentUserId(request), cmd == null ? new RefundReviewCommand() : cmd));
    }

    @PostMapping("/refund/{requestId}/reject")
    public Result<RefundRequestDTO> rejectRefund(@PathVariable Long requestId,
                                                 @RequestBody RefundReviewCommand cmd,
                                                 HttpServletRequest request) {
        requireAdmin(request);
        return Result.ok(paymentService.rejectRefundRequest(requestId, currentUserId(request), cmd));
    }

    @GetMapping("/order/page")
    public Result<PageResult<OrderDTO>> findOrderPage(OrderPageQuery query, HttpServletRequest request) {
        if (!isAdmin(request)) {
            query.setUserId(currentUserId(request));
        }
        return Result.ok(paymentService.findOrderPage(query));
    }

    @PostMapping("/order/onsite")
    public Result<OrderDTO> onsiteCreate(@RequestBody @Valid CreateOrderCommand cmd, HttpServletRequest request) {
        requireAdmin(request);
        if (cmd.getUserId() == null) {
            cmd.setUserId(currentUserId(request));
        }
        return Result.ok(paymentService.onsiteCreateOrder(cmd));
    }

    @GetMapping({"/reconciliation", "/reconciliation/daily"})
    public Result<ReconciliationReportDTO> reconciliation(@RequestParam String date) {
        return Result.ok(paymentService.reconcileDaily(date));
    }

    private void authorize(OrderDTO order, HttpServletRequest request) {
        if (!isAdmin(request) && !currentUserId(request).equals(order.getUserId())) {
            throw new BusinessException(403, "无权访问该订单");
        }
    }

    private Long currentUserId(HttpServletRequest request) {
        String value = request.getHeader(GlobalConstants.USER_ID_HEADER);
        if (value == null || value.isBlank()) {
            throw new BusinessException(401, "登录状态已失效");
        }
        return Long.valueOf(value);
    }

    private boolean isAdmin(HttpServletRequest request) {
        String roles = request.getHeader(GlobalConstants.USER_ROLES_HEADER);
        return roles != null && java.util.Arrays.stream(roles.split(","))
                .anyMatch(GlobalConstants::isBackofficeRole);
    }

    private void requireAdmin(HttpServletRequest request) {
        if (!isAdmin(request)) {
            throw new BusinessException(403, "仅管理员可以执行该操作");
        }
    }
}
