package com.base.mums.verification.app.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OccupancyDTO {
    private Long exhibitionId;
    private String venue;
    private int currentCount;
    private int maxCapacity;
    private double percentFull;
}
