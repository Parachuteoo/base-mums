package com.base.mums.verification.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.mums.verification.infrastructure.persistence.po.MuseumOccupancyPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface MuseumOccupancyMapper extends BaseMapper<MuseumOccupancyPO> {

    @Update("UPDATE museum_occupancy SET current_count = current_count + #{delta}, update_time = NOW() WHERE exhibition_id = #{exhibitionId} AND venue = #{venue}")
    int adjustCount(Long exhibitionId, String venue, int delta);

    @Update("UPDATE museum_occupancy SET current_count = #{currentCount}, update_time = NOW() WHERE exhibition_id = #{exhibitionId} AND venue = #{venue}")
    int syncCount(Long exhibitionId, String venue, int currentCount);
}
