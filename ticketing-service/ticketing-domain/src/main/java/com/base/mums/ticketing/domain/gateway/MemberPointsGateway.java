package com.base.mums.ticketing.domain.gateway;
import java.math.BigDecimal;
public interface MemberPointsGateway { void earn(Long userId, BigDecimal amount, String orderNo); void reverse(Long userId, BigDecimal amount, String orderNo); }
