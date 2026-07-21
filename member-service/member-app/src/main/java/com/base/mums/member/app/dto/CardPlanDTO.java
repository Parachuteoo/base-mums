package com.base.mums.member.app.dto;
import lombok.*;
import java.math.BigDecimal;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CardPlanDTO { private String planCode; private String planName; private BigDecimal price; private int validDays; private int priority; private String description; }
