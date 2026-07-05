package com.base.mums.reservation.domain.ticket;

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
public class TicketPriceConfig {

    private Long id;
    private Long exhibitionId;
    private String ticketType;
    private BigDecimal price;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;

    /** 是否免费票 */
    public boolean isFree() {
        return "FREE".equals(ticketType) || (price != null && price.compareTo(BigDecimal.ZERO) == 0);
    }

    /** 是否启用 */
    public boolean isEnabled() {
        return status != null && status == 1;
    }
}
