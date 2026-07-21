package com.base.mums.data.app.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OccupancyItemDTO {

    private Long exhibitionId;
    private String exhibitionName;
    private String venue;
    private Integer current;
    private Integer max;
}
