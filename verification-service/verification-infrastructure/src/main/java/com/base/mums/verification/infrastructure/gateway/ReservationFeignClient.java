package com.base.mums.verification.infrastructure.gateway;

import lombok.Data;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDate;
import java.time.LocalTime;

@FeignClient(name = "reservation-service")
public interface ReservationFeignClient {

    @Data
    class TimeSlotValidateDTO {
        private Long id;
        private Long exhibitionId;
        private LocalDate slotDate;
        private LocalTime startTime;
        private LocalTime endTime;
        private Integer status;
    }

    @GetMapping("/api/timeslot/internal/{id}")
    TimeSlotValidateDTO getTimeSlot(@PathVariable("id") Long id);
}
