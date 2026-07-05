package com.base.mums.reservation.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.mums.reservation.infrastructure.persistence.po.TimeSlotPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface TimeSlotMapper extends BaseMapper<TimeSlotPO> {

    /** 原子增加已预约数 */
    @Update("UPDATE exhibition_time_slot SET reserved_count = reserved_count + #{delta} WHERE id = #{id} AND reserved_count + #{delta} <= max_capacity AND deleted = 0")
    int incrementReservedCount(Long id, int delta);
}
