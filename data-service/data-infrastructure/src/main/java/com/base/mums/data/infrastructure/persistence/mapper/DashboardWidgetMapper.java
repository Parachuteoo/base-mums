package com.base.mums.data.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.mums.data.infrastructure.persistence.po.DashboardWidgetPO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DashboardWidgetMapper extends BaseMapper<DashboardWidgetPO> {
}
