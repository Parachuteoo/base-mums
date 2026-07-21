package com.base.mums.ticketing.app.service.impl;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.ticketing.app.assembler.OrderItemAssembler;
import com.base.mums.ticketing.app.assembler.PaymentOrderAssembler;
import com.base.mums.ticketing.app.assembler.TicketAssembler;
import com.base.mums.ticketing.app.dto.*;
import com.base.mums.ticketing.app.service.PaymentService;
import com.base.mums.ticketing.domain.gateway.CouponGateway;
import com.base.mums.ticketing.domain.gateway.MemberPointsGateway;
import com.base.mums.ticketing.domain.gateway.PaymentGateway;
import com.base.mums.ticketing.domain.gateway.ReservationConfirmGateway;
import com.base.mums.ticketing.domain.gateway.TicketPriceGateway;
import com.base.mums.ticketing.domain.order.OrderItem;
import com.base.mums.ticketing.domain.order.OrderItemRepository;
import com.base.mums.ticketing.domain.order.PaymentOrder;
import com.base.mums.ticketing.domain.order.PaymentOrderRepository;
import com.base.mums.ticketing.domain.refund.RefundRecord;
import com.base.mums.ticketing.domain.refund.RefundRecordRepository;
import com.base.mums.ticketing.domain.ticket.Ticket;
import com.base.mums.ticketing.domain.ticket.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentOrderRepository orderRepository;
    private final OrderItemRepository itemRepository;
    private final TicketRepository ticketRepository;
    private final RefundRecordRepository refundRecordRepository;
    private final PaymentGateway paymentGateway;
    private final CouponGateway couponGateway;
    private final MemberPointsGateway memberPointsGateway;
    private final ReservationConfirmGateway reservationConfirmGateway;
    private final TicketPriceGateway ticketPriceGateway;
    private final PaymentOrderAssembler orderAssembler;
    private final OrderItemAssembler itemAssembler;
    private final TicketAssembler ticketAssembler;

    @Override
    public OrderDTO createOrder(CreateOrderCommand cmd) {
        if (cmd.getUserId() == null) {
            throw new BusinessException(401, "无法识别当前用户");
        }
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();
        int totalQuantity = 0;
        for (CreateOrderCommand.OrderItemLine line : cmd.getItems()) {
            if (line.getQuantity() == null || line.getQuantity() <= 0) {
                throw new BusinessException(400, "票数必须大于 0");
            }
            totalQuantity += line.getQuantity();
            BigDecimal unitPrice = ticketPriceGateway.getPrice(cmd.getExhibitionId(), line.getTicketType());
            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(line.getQuantity()));
            totalAmount = totalAmount.add(subtotal);
            items.add(OrderItem.builder()
                    .ticketType(line.getTicketType())
                    .unitPrice(unitPrice)
                    .quantity(line.getQuantity())
                    .subtotal(subtotal)
                    .build());
        }
        if (totalQuantity == 0 || totalQuantity > 6) {
            throw new BusinessException(400, "每个订单最多购买 6 张票");
        }

        String orderNo = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        PaymentOrder order = PaymentOrder.builder()
                .orderNo(orderNo)
                .userId(cmd.getUserId())
                .exhibitionId(cmd.getExhibitionId())
                .slotId(cmd.getSlotId())
                .totalAmount(totalAmount)
                .discountAmount(BigDecimal.ZERO)
                .payAmount(totalAmount)
                .couponCode(cmd.getCouponCode())
                .orderStatus("UNPAID")
                .refundAmount(BigDecimal.ZERO)
                .onsiteFlag(0)
                .remark(cmd.getRemark())
                .build();
        orderRepository.save(order);
        order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException(500, "订单创建失败"));
        for (OrderItem item : items) {
            item.setOrderId(order.getId());
            item.setOrderNo(orderNo);
            itemRepository.save(item);
        }
        log.info("Order created: orderNo={}, totalAmount={}", orderNo, totalAmount);
        return enrichOrderDTO(order);
    }

    @Override
    public OrderDTO payOrder(PayOrderCommand cmd) {
        PaymentOrder order = requireOrder(cmd.getOrderNo());
        if (!order.canPay()) {
            throw new BusinessException(400, "当前订单状态不允许支付: " + order.getOrderStatus());
        }
        List<OrderItem> items = itemRepository.findByOrderId(order.getId());
        int quantity = items.stream().mapToInt(OrderItem::getQuantity).sum();
        boolean reservationCreated = false;
        boolean couponApplied = false;
        boolean paymentSucceeded = false;
        try {
            reservationConfirmGateway.reserveReservation(order.getSlotId(), order.getUserId(), quantity);
            reservationCreated = true;

            if (order.getCouponCode() != null && !order.getCouponCode().isBlank()) {
                BigDecimal discount = couponGateway.useCoupon(
                        order.getUserId(), order.getCouponCode(), order.getOrderNo(), order.getTotalAmount());
                discount = discount.max(BigDecimal.ZERO).min(order.getTotalAmount());
                order.setDiscountAmount(discount);
                order.setPayAmount(order.getTotalAmount().subtract(discount));
                orderRepository.updatePaid(order);
                couponApplied = true;
            }

            PaymentGateway.PaymentResponse response = paymentGateway.createPayment(
                    PaymentGateway.PaymentRequest.builder()
                            .orderNo(order.getOrderNo())
                            .amount(order.getPayAmount())
                            .description("Museum Ticket Order " + order.getOrderNo())
                            .build());
            if (!response.isSuccess()) {
                throw new BusinessException(400, "支付失败: " + response.getMessage());
            }
            paymentSucceeded = true;
            order.setOrderStatus("PAID");
            order.setPaymentMethod(cmd.getPaymentMethod());
            order.setTransactionId(response.getTransactionId());
            order.setPaidTime(LocalDateTime.now());
            orderRepository.updatePaid(order);

            List<Ticket> tickets = new ArrayList<>();
            for (OrderItem item : items) {
                for (int i = 0; i < item.getQuantity(); i++) {
                    tickets.add(Ticket.builder()
                            .ticketNo("TKT" + UUID.randomUUID().toString().replace("-", "").substring(0, 12))
                            .orderId(order.getId()).orderNo(order.getOrderNo())
                            .orderItemId(item.getId()).userId(order.getUserId())
                            .exhibitionId(order.getExhibitionId()).slotId(order.getSlotId())
                            .ticketType(item.getTicketType()).price(item.getUnitPrice())
                            .verifyStatus("UNUSED").build());
                }
            }
            ticketRepository.batchSave(tickets);
            try {
                memberPointsGateway.earn(order.getUserId(), order.getPayAmount(), order.getOrderNo());
            } catch (Exception e) {
                log.warn("Member points grant skipped for order {}: {}", order.getOrderNo(), e.getMessage());
            }
            log.info("Order paid: orderNo={}, tickets={}", order.getOrderNo(), tickets.size());
            return enrichOrderDTO(order);
        } catch (RuntimeException e) {
            if (!paymentSucceeded) {
                if (couponApplied) {
                    releaseCouponQuietly(order);
                }
                if (reservationCreated) {
                    cancelReservationQuietly(order.getSlotId(), quantity);
                }
            }
            throw e;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDTO queryOrder(String orderNo) {
        return enrichOrderDTO(requireOrder(orderNo));
    }

    @Override
    public OrderDTO cancelOrder(CancelOrderCommand cmd) {
        PaymentOrder order = requireOrder(cmd.getOrderNo());
        if (!order.canCancel()) {
            throw new BusinessException(400, "只有待支付订单可以取消");
        }
        order.setOrderStatus("CANCELLED");
        orderRepository.updatePaid(order);
        return enrichOrderDTO(order);
    }

    @Override
    public RefundRequestDTO submitRefundRequest(RefundCommand cmd) {
        PaymentOrder order = requireOrder(cmd.getOrderNo());
        if (!order.canRefund()) {
            throw new BusinessException(400, "当前订单状态不允许申请退款: " + order.getOrderStatus());
        }
        if (refundRecordRepository.existsPendingByOrderId(order.getId())) {
            throw new BusinessException(400, "该订单已有待审核的退款申请，请勿重复提交");
        }
        List<Ticket> ticketsToRefund = resolveRefundTickets(order, cmd.getTicketIds());
        if (ticketsToRefund.isEmpty()) {
            throw new BusinessException(400, "没有可申请退款的未核销门票");
        }
        BigDecimal requested = ticketsToRefund.stream().map(Ticket::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal refundable = amountOrZero(order.getPayAmount()).subtract(amountOrZero(order.getRefundAmount()));
        BigDecimal refundAmount = requested.min(refundable).max(BigDecimal.ZERO);
        if (refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(400, "订单没有可申请退款的金额");
        }

        RefundRecord request = refundRecordRepository.save(RefundRecord.builder()
                .orderId(order.getId()).orderNo(order.getOrderNo())
                .refundAmount(refundAmount).refundReason(cmd.getRefundReason().trim())
                .refundStatus("PENDING")
                .refundTicketIds(ticketsToRefund.stream().map(t -> String.valueOf(t.getId()))
                        .collect(Collectors.joining(",")))
                .applicantId(cmd.getApplicantId()).build());
        log.info("Refund application submitted: requestId={}, orderNo={}, amount={}",
                request.getId(), order.getOrderNo(), refundAmount);
        return toRefundRequestDTO(request, order);
    }

    @Override
    public RefundRequestDTO approveRefundRequest(Long requestId, Long reviewerId, RefundReviewCommand cmd) {
        RefundRecord request = requireRefundRequestForUpdate(requestId);
        PaymentOrder order = requireOrder(request.getOrderNo());
        if (!order.canRefund()) {
            throw new BusinessException(400, "当前订单状态不允许退款: " + order.getOrderStatus());
        }
        List<Long> ticketIds = parseTicketIds(request.getRefundTicketIds());
        List<Ticket> ticketsToRefund = resolveRefundTickets(order, ticketIds);
        if (ticketsToRefund.size() != ticketIds.size()) {
            throw new BusinessException(400, "申请中的门票状态已变化，请驳回后让用户重新申请");
        }
        BigDecimal refundable = amountOrZero(order.getPayAmount()).subtract(amountOrZero(order.getRefundAmount()));
        if (request.getRefundAmount().compareTo(refundable) > 0) {
            throw new BusinessException(400, "申请退款金额已超过订单当前可退金额");
        }
        try {
            request.startApproval(reviewerId, cmd == null ? null : cmd.getReviewReason());
        } catch (IllegalStateException e) {
            throw new BusinessException(400, e.getMessage());
        }
        refundRecordRepository.save(request);

        PaymentGateway.RefundResponse response = paymentGateway.createRefund(
                PaymentGateway.RefundRequest.builder()
                        .orderNo(order.getOrderNo()).transactionId(order.getTransactionId())
                        .refundAmount(request.getRefundAmount()).totalAmount(order.getPayAmount())
                        .reason(request.getRefundReason()).build());
        if (!response.isSuccess()) {
            throw new BusinessException(500, "支付渠道退款失败: " + response.getMessage());
        }

        order.addRefundAmount(request.getRefundAmount());
        order.setOrderStatus(order.getRefundAmount().compareTo(order.getPayAmount()) >= 0
                ? "FULL_REFUND" : "PARTIAL_REFUND");
        orderRepository.updatePaid(order);
        List<String> ticketNos = ticketsToRefund.stream().map(Ticket::getTicketNo).collect(Collectors.toList());
        ticketRepository.batchUpdateByVerifyStatus(ticketNos, "REFUNDED", null);
        request.complete(response.getRefundTransactionId());
        request = refundRecordRepository.save(request);

        cancelReservationQuietly(order.getSlotId(), ticketsToRefund.size());
        try {
            memberPointsGateway.reverse(order.getUserId(), request.getRefundAmount(), order.getOrderNo());
        } catch (Exception e) {
            log.warn("Member points reversal skipped for refund {}: {}", order.getOrderNo(), e.getMessage());
        }
        log.info("Refund application approved: requestId={}, orderNo={}, reviewer={}",
                request.getId(), order.getOrderNo(), reviewerId);
        return toRefundRequestDTO(request, order);
    }

    @Override
    public RefundRequestDTO rejectRefundRequest(Long requestId, Long reviewerId, RefundReviewCommand cmd) {
        if (cmd == null || cmd.getReviewReason() == null || cmd.getReviewReason().isBlank()) {
            throw new BusinessException(400, "驳回退款申请时必须填写原因");
        }
        RefundRecord request = requireRefundRequestForUpdate(requestId);
        try {
            request.reject(reviewerId, cmd.getReviewReason().trim());
        } catch (IllegalStateException e) {
            throw new BusinessException(400, e.getMessage());
        }
        request = refundRecordRepository.save(request);
        log.info("Refund application rejected: requestId={}, reviewer={}", requestId, reviewerId);
        return toRefundRequestDTO(request, requireOrder(request.getOrderNo()));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<RefundRequestDTO> findRefundRequestPage(RefundPageQuery query) {
        long total = refundRecordRepository.countPage(query.getStatus(), query.getKeyword());
        List<RefundRequestDTO> records = refundRecordRepository
                .findPage(query.getStatus(), query.getKeyword(), query.getPageNum(), query.getPageSize())
                .stream()
                .map(record -> toRefundRequestDTO(record, requireOrder(record.getOrderNo())))
                .collect(Collectors.toList());
        return PageResult.of(total, query.getPageNum(), query.getPageSize(), records);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<OrderDTO> findOrderPage(OrderPageQuery query) {
        long total = orderRepository.countPage(query.getUserId(), query.getOrderStatus(), query.getStartDate(),
                query.getEndDate(), query.getKeyword());
        List<OrderDTO> records = orderRepository.findPage(query.getUserId(), query.getOrderStatus(),
                        query.getStartDate(), query.getEndDate(), query.getKeyword(),
                        (long) query.getPageNum(), (long) query.getPageSize())
                .stream().map(this::enrichOrderDTO).collect(Collectors.toList());
        return PageResult.of(total, query.getPageNum(), query.getPageSize(), records);
    }

    @Override
    public OrderDTO onsiteCreateOrder(CreateOrderCommand cmd) {
        OrderDTO dto = createOrder(cmd);
        PaymentOrder onsiteOrder = requireOrder(dto.getOrderNo());
        onsiteOrder.markAsOnsite();
        orderRepository.updatePaid(onsiteOrder);
        PayOrderCommand pay = new PayOrderCommand();
        pay.setOrderNo(dto.getOrderNo());
        pay.setPaymentMethod("COUNTER_CASH");
        return payOrder(pay);
    }

    @Override
    @Transactional(readOnly = true)
    public ReconciliationReportDTO reconcileDaily(String date) {
        List<PaymentOrder> orders = orderRepository.findByDate(date);
        long paidOrders = orders.stream().filter(o -> List.of("PAID", "PARTIAL_REFUND", "FULL_REFUND")
                .contains(o.getOrderStatus())).count();
        long refundedOrders = orders.stream().filter(o -> "FULL_REFUND".equals(o.getOrderStatus())).count();
        long totalRefunds = orders.stream().filter(o -> List.of("PARTIAL_REFUND", "FULL_REFUND")
                .contains(o.getOrderStatus())).count();
        BigDecimal totalAmount = orders.stream().map(PaymentOrder::getTotalAmount).map(this::amountOrZero)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal paidAmount = orders.stream()
                .filter(o -> List.of("PAID", "PARTIAL_REFUND", "FULL_REFUND").contains(o.getOrderStatus()))
                .map(PaymentOrder::getPayAmount).map(this::amountOrZero).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal refundedAmount = orders.stream().map(PaymentOrder::getRefundAmount).map(this::amountOrZero)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return ReconciliationReportDTO.builder()
                .date(date).totalOrders(orders.size()).paidOrders(paidOrders)
                .unpaidOrders(orders.stream().filter(o -> "UNPAID".equals(o.getOrderStatus())).count())
                .refundedOrders(refundedOrders).totalAmount(totalAmount).paidAmount(paidAmount)
                .refundedAmount(refundedAmount).totalRefunds(totalRefunds)
                .totalRefundAmount(refundedAmount).netAmount(paidAmount.subtract(refundedAmount)).build();
    }

    private PaymentOrder requireOrder(String orderNo) {
        return orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException(400, "订单不存在"));
    }

    private BigDecimal amountOrZero(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }

    private RefundRecord requireRefundRequestForUpdate(Long requestId) {
        return refundRecordRepository.findByIdForUpdate(requestId)
                .orElseThrow(() -> new BusinessException(400, "退款申请不存在"));
    }

    private List<Ticket> resolveRefundTickets(PaymentOrder order, List<Long> ticketIds) {
        if (ticketIds == null || ticketIds.isEmpty()) {
            return ticketRepository.findUnusedByOrderId(order.getId());
        }
        return ticketIds.stream().distinct()
                .map(id -> ticketRepository.findById(id)
                        .orElseThrow(() -> new BusinessException(400, "门票不存在: " + id)))
                .peek(ticket -> {
                    if (!order.getId().equals(ticket.getOrderId()) || !"UNUSED".equals(ticket.getVerifyStatus())) {
                        throw new BusinessException(400, "只能申请退款该订单中尚未核销的门票");
                    }
                })
                .collect(Collectors.toList());
    }

    private List<Long> parseTicketIds(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        try {
            return java.util.Arrays.stream(value.split(","))
                    .filter(part -> !part.isBlank()).map(String::trim).map(Long::valueOf).toList();
        } catch (NumberFormatException e) {
            throw new BusinessException(500, "退款申请中的门票数据无效");
        }
    }

    private RefundRequestDTO toRefundRequestDTO(RefundRecord record, PaymentOrder order) {
        return RefundRequestDTO.builder()
                .id(record.getId()).orderId(record.getOrderId()).orderNo(record.getOrderNo())
                .orderUserId(order.getUserId()).refundAmount(record.getRefundAmount())
                .refundReason(record.getRefundReason()).refundStatus(record.getRefundStatus())
                .transactionId(record.getTransactionId()).ticketIds(parseTicketIds(record.getRefundTicketIds()))
                .applicantId(record.getApplicantId()).reviewerId(record.getOperatorId())
                .reviewReason(record.getReviewReason()).reviewTime(record.getReviewTime())
                .createTime(record.getCreateTime()).updateTime(record.getUpdateTime()).build();
    }

    private void cancelReservationQuietly(Long slotId, int quantity) {
        try {
            reservationConfirmGateway.cancelReservation(slotId, quantity);
        } catch (Exception e) {
            log.error("Failed to release reservation slot {}", slotId, e);
        }
    }

    private void releaseCouponQuietly(PaymentOrder order) {
        try {
            couponGateway.releaseCoupon(order.getUserId(), order.getCouponCode(), order.getOrderNo());
        } catch (Exception e) {
            log.error("Failed to release coupon {} for order {}", order.getCouponCode(), order.getOrderNo(), e);
        }
    }

    private OrderDTO enrichOrderDTO(PaymentOrder order) {
        OrderDTO dto = orderAssembler.toDTO(order);
        dto.setItems(itemAssembler.toDTOList(itemRepository.findByOrderId(order.getId())));
        dto.setTickets(ticketAssembler.toDTOList(ticketRepository.findByOrderId(order.getId())));
        dto.setRefundRequests(refundRecordRepository.findByOrderId(order.getId()).stream()
                .map(record -> toRefundRequestDTO(record, order)).collect(Collectors.toList()));
        return dto;
    }
}
