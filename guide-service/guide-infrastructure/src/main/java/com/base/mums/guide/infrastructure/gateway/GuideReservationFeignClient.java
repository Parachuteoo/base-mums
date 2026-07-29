package com.base.mums.guide.infrastructure.gateway;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** 讲解服务访问预约时段服务的声明式客户端。 */
@FeignClient(name = "reservation-service", contextId = "guideReservationFeignClient")
public interface GuideReservationFeignClient {

    @GetMapping("/api/timeslot/exhibition/{exhibitionId}")
    ApiResponse<List<TimeSlot>> findByExhibition(@PathVariable("exhibitionId") Long exhibitionId);

    record TimeSlot(Long id,
                    Long exhibitionId,
                    LocalDate slotDate,
                    LocalTime startTime,
                    LocalTime endTime,
                    Integer maxCapacity,
                    Integer reservedCount,
                    Integer remainingCapacity,
                    Integer status,
                    boolean nearCapacity) {
    }

    record ApiResponse<T>(Integer code, String message, T data, Long timestamp) {
    }
}
