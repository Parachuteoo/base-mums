package com.base.mums.verification.domain.occupancy;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MuseumOccupancy {

    private Long id;
    private Long exhibitionId;
    private String venue;
    private Integer currentCount;
    private Integer maxCapacity;
    private LocalDateTime updateTime;

    public boolean canEnter() { return currentCount < maxCapacity; }
    public boolean isFull() { return currentCount >= maxCapacity; }
    public double percentFull() {
        if (maxCapacity == null || maxCapacity == 0) return 0;
        return (double) currentCount / maxCapacity * 100;
    }
}
