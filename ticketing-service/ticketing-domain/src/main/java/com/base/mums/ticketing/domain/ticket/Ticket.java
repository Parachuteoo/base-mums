package com.base.mums.ticketing.domain.ticket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Ticket {

    private Long id;
    private String ticketNo;
    private Long orderId;
    private String orderNo;
    private Long orderItemId;
    private Long userId;
    private Long exhibitionId;
    private Long slotId;
    private String ticketType;
    private BigDecimal price;
    private String verifyStatus;
    private LocalDateTime verifyTime;
    private String verifyDeviceId;
    private String qrCodeHash;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;

    public boolean canVerify() { return "UNUSED".equals(verifyStatus); }
    public boolean isUsed() { return "USED".equals(verifyStatus); }
    public boolean isRefunded() { return "REFUNDED".equals(verifyStatus); }
}
