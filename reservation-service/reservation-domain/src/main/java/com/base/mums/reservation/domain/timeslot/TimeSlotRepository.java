package com.base.mums.reservation.domain.timeslot;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TimeSlotRepository {

    TimeSlot save(TimeSlot timeSlot);

    Optional<TimeSlot> findById(Long id);

    List<TimeSlot> findByExhibitionId(Long exhibitionId);

    List<TimeSlot> findByExhibitionAndDate(Long exhibitionId, LocalDate slotDate);

    int updateById(TimeSlot timeSlot);

    int deleteById(Long id);

    /** 增加已预约数（原子操作） */
    int incrementReservedCount(Long id, int delta);

    /** 批量保存时段 */
    List<TimeSlot> batchSave(List<TimeSlot> timeSlots);
}
