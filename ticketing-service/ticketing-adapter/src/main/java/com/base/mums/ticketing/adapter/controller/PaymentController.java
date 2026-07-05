package com.base.mums.ticketing.adapter.controller;

import com.base.mums.common.core.result.Result;
import com.base.mums.ticketing.app.dto.*;
import com.base.mums.ticketing.app.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payment")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/order/create")
    public Result<OrderDTO> createOrder(@RequestBody @Valid CreateOrderCommand cmd) {
        return Result.ok(paymentService.createOrder(cmd));
    }

    @PostMapping("/order/pay")
    public Result<OrderDTO> payOrder(@RequestBody @Valid PayOrderCommand cmd) {
        return Result.ok(paymentService.payOrder(cmd));
    }

    @GetMapping("/order/{orderNo}")
    public Result<OrderDTO> queryOrder(@PathVariable String orderNo) {
        return Result.ok(paymentService.queryOrder(orderNo));
    }

    @PostMapping("/order/refund")
    public Result<OrderDTO> refundOrder(@RequestBody @Valid RefundCommand cmd) {
        return Result.ok(paymentService.refundOrder(cmd));
    }

    @GetMapping("/order/page")
    public Result<PageResult<OrderDTO>> findOrderPage(OrderPageQuery query) {
        return Result.ok(paymentService.findOrderPage(query));
    }

    @PostMapping("/order/onsite")
    public Result<OrderDTO> onsiteCreate(@RequestBody @Valid CreateOrderCommand cmd) {
        return Result.ok(paymentService.onsiteCreateOrder(cmd));
    }

    @GetMapping("/reconciliation/daily")
    public Result<ReconciliationReportDTO> reconciliation(@RequestParam String date) {
        return Result.ok(paymentService.reconcileDaily(date));
    }
}
