package com.base.mums.verification.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("museum_occupancy")
public class MuseumOccupancyPO {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long exhibitionId;
    private String venue;
    private Integer currentCount;
    private Integer maxCapacity;
    private LocalDateTime updateTime;
}
