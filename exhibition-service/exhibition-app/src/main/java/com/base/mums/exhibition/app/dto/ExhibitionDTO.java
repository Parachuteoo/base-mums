package com.base.mums.exhibition.app.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class ExhibitionDTO {

    private Long id;
    private String exhibitionCode;
    private String exhibitionName;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer status;
    private String posterUrl;
    private String organizer;
    private String venue;
    private LocalDateTime createTime;
}
