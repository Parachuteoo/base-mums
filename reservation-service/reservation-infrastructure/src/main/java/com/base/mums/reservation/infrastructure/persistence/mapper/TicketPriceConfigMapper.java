package com.base.mums.reservation.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.mums.reservation.infrastructure.persistence.po.TicketPriceConfigPO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TicketPriceConfigMapper extends BaseMapper<TicketPriceConfigPO> {
}
