package com.base.mums.reservation.app.service;

import com.base.mums.reservation.app.dto.TimeSlotCreateCommand;
import com.base.mums.reservation.app.dto.TimeSlotDTO;

import java.time.LocalDate;
import java.util.List;

public interface TimeSlotService {

    TimeSlotDTO create(TimeSlotCreateCommand cmd);

    List<TimeSlotDTO> batchCreate(List<TimeSlotCreateCommand> commands);

    List<TimeSlotDTO> findByExhibition(Long exhibitionId);

    List<TimeSlotDTO> findByExhibitionAndDate(Long exhibitionId, LocalDate date);

    TimeSlotDTO findById(Long id);

    void delete(Long id);

    /** 查询剩余可预约数 */
    int getRemainingCapacity(Long slotId);
}
