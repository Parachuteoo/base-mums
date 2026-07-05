package com.base.mums.guide.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.mums.guide.infrastructure.persistence.po.GuideSchedulePO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GuideScheduleMapper extends BaseMapper<GuideSchedulePO> {
}
