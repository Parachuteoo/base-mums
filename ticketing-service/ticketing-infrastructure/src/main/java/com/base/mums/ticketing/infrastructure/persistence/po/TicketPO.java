package com.base.mums.ticketing.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.base.mums.common.core.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ticket")
public class TicketPO extends BaseEntity {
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
}
