package com.base.mums.ticketing.domain.gateway;

import java.math.BigDecimal;

/** 从预约服务读取服务端权威票价，禁止使用客户端提交价格。 */
public interface TicketPriceGateway {
    BigDecimal getPrice(Long exhibitionId, String ticketType);
}
