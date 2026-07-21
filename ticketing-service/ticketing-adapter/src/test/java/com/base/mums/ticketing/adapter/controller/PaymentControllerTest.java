package com.base.mums.ticketing.adapter.controller;

import com.base.mums.ticketing.app.dto.ReconciliationReportDTO;
import com.base.mums.ticketing.app.dto.RefundPageQuery;
import com.base.mums.ticketing.app.dto.RefundRequestDTO;
import com.base.mums.ticketing.app.dto.RefundReviewCommand;
import com.base.mums.ticketing.app.dto.PageResult;
import com.base.mums.ticketing.app.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class PaymentControllerTest {

    private PaymentService paymentService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        paymentService = mock(PaymentService.class);
        mockMvc = standaloneSetup(new PaymentController(paymentService)).build();
    }

    @Test
    void exposesDocumentedReconciliationEndpoint() throws Exception {
        ReconciliationReportDTO report = ReconciliationReportDTO.builder()
                .date("2026-07-16")
                .totalOrders(3)
                .totalAmount(new BigDecimal("250.00"))
                .refundedAmount(new BigDecimal("100.00"))
                .totalRefunds(1)
                .totalRefundAmount(new BigDecimal("100.00"))
                .netAmount(new BigDecimal("150.00"))
                .build();
        when(paymentService.reconcileDaily("2026-07-16")).thenReturn(report);

        mockMvc.perform(get("/api/payment/reconciliation")
                        .param("date", "2026-07-16"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.date").value("2026-07-16"))
                .andExpect(jsonPath("$.data.totalOrders").value(3))
                .andExpect(jsonPath("$.data.totalRefunds").value(1))
                .andExpect(jsonPath("$.data.totalRefundAmount").value(100.0))
                .andExpect(jsonPath("$.data.netAmount").value(150.0));

        verify(paymentService).reconcileDaily("2026-07-16");
    }

    @Test
    void adminCanListPendingRefundApplications() throws Exception {
        when(paymentService.findRefundRequestPage(org.mockito.ArgumentMatchers.any(RefundPageQuery.class)))
                .thenReturn(PageResult.of(1, 1, 10, java.util.List.of(
                        RefundRequestDTO.builder().id(12L).refundStatus("PENDING").build())));

        mockMvc.perform(get("/api/payment/refund/page")
                        .header("X-User-Id", "1")
                        .header("X-User-Roles", "ADMIN")
                        .param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].refundStatus").value("PENDING"));
    }

    @Test
    void superAdminCanListPendingRefundApplications() throws Exception {
        when(paymentService.findRefundRequestPage(org.mockito.ArgumentMatchers.any(RefundPageQuery.class)))
                .thenReturn(PageResult.of(0, 1, 10, java.util.List.of()));

        mockMvc.perform(get("/api/payment/refund/page")
                        .header("X-User-Id", "1")
                        .header("X-User-Roles", "SUPER_ADMIN")
                        .param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(0));
    }

    @Test
    void adminCanApproveRefundApplication() throws Exception {
        when(paymentService.approveRefundRequest(
                org.mockito.ArgumentMatchers.eq(12L),
                org.mockito.ArgumentMatchers.eq(2L),
                org.mockito.ArgumentMatchers.any(RefundReviewCommand.class)))
                .thenReturn(RefundRequestDTO.builder().id(12L).refundStatus("SUCCESS").build());

        mockMvc.perform(post("/api/payment/refund/12/approve")
                        .header("X-User-Id", "2")
                        .header("X-User-Roles", "ADMIN")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.refundStatus").value("SUCCESS"));
    }
}
