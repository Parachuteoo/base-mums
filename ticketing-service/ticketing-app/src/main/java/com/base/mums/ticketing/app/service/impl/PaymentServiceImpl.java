package com.base.mums.ticketing.app.service.impl;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.ticketing.app.assembler.OrderItemAssembler;
import com.base.mums.ticketing.app.assembler.PaymentOrderAssembler;
import com.base.mums.ticketing.app.assembler.TicketAssembler;
import com.base.mums.ticketing.app.dto.*;
import com.base.mums.ticketing.app.service.PaymentService;
import com.base.mums.ticketing.domain.gateway.PaymentGateway;
import com.base.mums.ticketing.domain.gateway.ReservationConfirmGateway;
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
import java.time.LocalDate;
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
    private final ReservationConfirmGateway reservationConfirmGateway;
    private final PaymentOrderAssembler orderAssembler;
    private final OrderItemAssembler itemAssembler;
    private final TicketAssembler ticketAssembler;

    @Override
    public OrderDTO createOrder(CreateOrderCommand cmd) {
        // Calculate totals from ticket_price_config (simplified: use unitPrice from command or default)
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();

        for (CreateOrderCommand.OrderItemLine line : cmd.getItems()) {
            BigDecimal unitPrice = line.getUnitPrice() != null ? line.getUnitPrice() : BigDecimal.ZERO;
            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(line.getQuantity()));
            totalAmount = totalAmount.add(subtotal);

            OrderItem item = OrderItem.builder()
                    .ticketType(line.getTicketType())
                    .unitPrice(unitPrice)
                    .quantity(line.getQuantity())
                    .subtotal(subtotal)
                    .build();
            items.add(item);
        }

        String orderNo = UUID.randomUUID().toString().replace("-", "").substring(0, 16);

        PaymentOrder order = PaymentOrder.builder()
                .orderNo(orderNo)
                .userId(cmd.getUserId())
                .exhibitionId(cmd.getExhibitionId())
                .slotId(cmd.getSlotId())
                .totalAmount(totalAmount)
                .payAmount(totalAmount)
                .orderStatus("UNPAID")
                .refundAmount(BigDecimal.ZERO)
                .onsiteFlag(0)
                .remark(cmd.getRemark())
                .build();
        orderRepository.save(order);
        order = orderRepository.findByOrderNo(orderNo).orElseThrow(() -> new BusinessException(500, "订单创建失败"));

        for (OrderItem item : items) {
            item.setOrderId(order.getId());
            item.setOrderNo(orderNo);
            itemRepository.save(item);
        }

        OrderDTO dto = enrichOrderDTO(order);
        log.info("Order created: orderNo={}, totalAmount={}", orderNo, totalAmount);
        return dto;
    }

    @Override
    public OrderDTO payOrder(PayOrderCommand cmd) {
        PaymentOrder order = orderRepository.findByOrderNo(cmd.getOrderNo())
                .orElseThrow(() -> new BusinessException(400, "订单不存在"));

        if (!order.canPay()) {
            throw new BusinessException(400, "订单状态不允许支付: " + order.getOrderStatus());
        }

        // Call mock payment gateway
        PaymentGateway.PaymentResponse paymentResp = paymentGateway.createPayment(
                PaymentGateway.PaymentRequest.builder()
                        .orderNo(cmd.getOrderNo())
                        .amount(order.getPayAmount())
                        .description("Museum Ticket Order " + cmd.getOrderNo())
                        .build());

        if (!paymentResp.isSuccess()) {
            throw new BusinessException(400, "支付失败: " + paymentResp.getMessage());
        }

        // Update order status
        order.setOrderStatus("PAID");
        order.setPaymentMethod(cmd.getPaymentMethod());
        order.setTransactionId(paymentResp.getTransactionId());
        order.setPaidTime(LocalDateTime.now());
        orderRepository.updatePaid(order);

        // Generate tickets
        List<OrderItem> items = itemRepository.findByOrderId(order.getId());
        List<Ticket> allTickets = new ArrayList<>();
        for (OrderItem item : items) {
            for (int i = 0; i < item.getQuantity(); i++) {
                String ticketNo = "TKT" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
                Ticket ticket = Ticket.builder()
                        .ticketNo(ticketNo)
                        .orderId(order.getId()).orderNo(order.getOrderNo())
                        .orderItemId(item.getId())
                        .userId(order.getUserId())
                        .exhibitionId(order.getExhibitionId()).slotId(order.getSlotId())
                        .ticketType(item.getTicketType()).price(item.getUnitPrice())
                        .verifyStatus("UNUSED")
                        .build();
                allTickets.add(ticket);
            }
        }
        ticketRepository.batchSave(allTickets);

        // Confirm reservation
        try {
            reservationConfirmGateway.confirmReservation(order.getSlotId(),
                    items.stream().mapToInt(OrderItem::getQuantity).sum());
        } catch (Exception e) {
            log.error("Failed to confirm reservation for order {}", order.getOrderNo(), e);
        }

        log.info("Order paid: orderNo={}, tickets={}", cmd.getOrderNo(), allTickets.size());
        return enrichOrderDTO(order);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDTO queryOrder(String orderNo) {
        PaymentOrder order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException(400, "订单不存在"));
        return enrichOrderDTO(order);
    }

    @Override
    public OrderDTO refundOrder(RefundCommand cmd) {
        PaymentOrder order = orderRepository.findByOrderNo(cmd.getOrderNo())
                .orElseThrow(() -> new BusinessException(400, "订单不存在"));

        if (!order.canRefund()) {
            throw new BusinessException(400, "订单状态不允许退款: " + order.getOrderStatus());
        }

        // Determine tickets to refund
        List<Ticket> ticketsToRefund;
        if (cmd.getTicketIds() == null || cmd.getTicketIds().isEmpty()) {
            ticketsToRefund = ticketRepository.findUnusedByOrderId(order.getId());
        } else {
            ticketsToRefund = cmd.getTicketIds().stream()
                    .map(id -> ticketRepository.findById(id).orElseThrow(() -> new BusinessException(400, "票不存在: " + id)))
                    .collect(Collectors.toList());
        }

        if (ticketsToRefund.isEmpty()) {
            throw new BusinessException(400, "没有可退款的票");
        }

        BigDecimal refundAmount = ticketsToRefund.stream()
                .map(Ticket::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add);

        PaymentGateway.RefundResponse refundResp = paymentGateway.createRefund(
                PaymentGateway.RefundRequest.builder()
                        .orderNo(cmd.getOrderNo())
                        .transactionId(order.getTransactionId())
                        .refundAmount(refundAmount)
                        .totalAmount(order.getTotalAmount())
                        .reason(cmd.getRefundReason())
                        .build());

        if (!refundResp.isSuccess()) {
            throw new BusinessException(500, "退款失败: " + refundResp.getMessage());
        }

        // Update order status
        order.addRefundAmount(refundAmount);
        String newStatus = order.getRefundAmount().compareTo(order.getTotalAmount()) >= 0 ? "FULL_REFUND" : "PARTIAL_REFUND";
        order.setOrderStatus(newStatus);
        orderRepository.updatePaid(order);

        // Mark tickets as refunded
        List<String> ticketNos = ticketsToRefund.stream().map(Ticket::getTicketNo).collect(Collectors.toList());
        ticketRepository.batchUpdateByVerifyStatus(ticketNos, "REFUNDED", null);

        // Create refund record
        RefundRecord record = RefundRecord.builder()
                .orderId(order.getId()).orderNo(cmd.getOrderNo())
                .refundAmount(refundAmount).refundReason(cmd.getRefundReason())
                .refundStatus("SUCCESS").transactionId(refundResp.getRefundTransactionId())
                .refundTicketIds(ticketsToRefund.stream().map(t -> String.valueOf(t.getId())).collect(Collectors.joining(",")))
                .operatorId(cmd.getOperatorId())
                .build();
        refundRecordRepository.save(record);

        // Cancel reservation for refunded quantity
        try {
            reservationConfirmGateway.cancelReservation(order.getSlotId(), ticketsToRefund.size());
        } catch (Exception e) {
            log.error("Failed to cancel reservation for refund {}", order.getOrderNo(), e);
        }

        log.info("Order refunded: orderNo={}, amount={}, tickets={}", cmd.getOrderNo(), refundAmount, ticketsToRefund.size());
        return enrichOrderDTO(order);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<OrderDTO> findOrderPage(OrderPageQuery query) {
        long total = orderRepository.countPage(query.getOrderStatus(), query.getStartDate(), query.getEndDate(), query.getKeyword());
        List<PaymentOrder> orders = orderRepository.findPage(query.getOrderStatus(), query.getStartDate(), query.getEndDate(),
                query.getKeyword(), (long) query.getPageNum(), (long) query.getPageSize());
        List<OrderDTO> dtoList = orders.stream().map(this::enrichOrderDTO).collect(Collectors.toList());
        return PageResult.of(total, query.getPageNum(), query.getPageSize(), dtoList);
    }

    @Override
    public OrderDTO onsiteCreateOrder(CreateOrderCommand cmd) {
        OrderDTO dto = createOrder(cmd);
        // Auto-pay immediately for onsite
        PayOrderCommand payCmd = new PayOrderCommand();
        payCmd.setOrderNo(dto.getOrderNo());
        payCmd.setPaymentMethod("COUNTER_CASH");
        return payOrder(payCmd);
    }

    @Override
    @Transactional(readOnly = true)
    public ReconciliationReportDTO reconcileDaily(String date) {
        List<PaymentOrder> orders = orderRepository.findByDate(date);
        long totalOrders = orders.size();
        long paidOrders = orders.stream().filter(o -> "PAID".equals(o.getOrderStatus()) || "PARTIAL_REFUND".equals(o.getOrderStatus()) || "FULL_REFUND".equals(o.getOrderStatus())).count();
        long unpaidOrders = orders.stream().filter(o -> "UNPAID".equals(o.getOrderStatus())).count();
        long refundedOrders = orders.stream().filter(o -> "FULL_REFUND".equals(o.getOrderStatus())).count();
        BigDecimal totalAmount = orders.stream().map(PaymentOrder::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal paidAmount = orders.stream().filter(PaymentOrder::isPaid).map(PaymentOrder::getPayAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal refundedAmount = orders.stream().map(PaymentOrder::getRefundAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        return ReconciliationReportDTO.builder()
                .date(date).totalOrders(totalOrders).paidOrders(paidOrders)
                .unpaidOrders(unpaidOrders).refundedOrders(refundedOrders)
                .totalAmount(totalAmount).paidAmount(paidAmount).refundedAmount(refundedAmount)
                .build();
    }

    private OrderDTO enrichOrderDTO(PaymentOrder order) {
        OrderDTO dto = orderAssembler.toDTO(order);
        List<OrderItem> items = itemRepository.findByOrderId(order.getId());
        dto.setItems(itemAssembler.toDTOList(items));
        List<Ticket> tickets = ticketRepository.findByOrderId(order.getId());
        dto.setTickets(ticketAssembler.toDTOList(tickets));
        return dto;
    }
}
