package com.base.mums.guide.app.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class GuideDTO {

    private Long id;
    private String name;
    private String avatar;
    private String languages;
    private String bio;
    private Integer status;
    private BigDecimal rating;
    private Integer reviewCount;
    private LocalDateTime createTime;
}
