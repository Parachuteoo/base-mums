package com.base.mums.reservation.domain.timeslot;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimeSlot {

    private Long id;
    private Long exhibitionId;
    private LocalDate slotDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer maxCapacity;
    private Integer reservedCount;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;

    /** 剩余可预约数 */
    public int remainingCapacity() {
        return Math.max(0, maxCapacity - reservedCount);
    }

    /** 是否已满 */
    public boolean isFull() {
        return reservedCount >= maxCapacity;
    }

    /** 是否超过 80% 预警线 */
    public boolean isNearCapacity() {
        return maxCapacity > 0 && (double) reservedCount / maxCapacity >= 0.8;
    }

    /** 是否启用 */
    public boolean isEnabled() {
        return status != null && status == 1;
    }
}
