package com.base.mums.member.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.mums.member.infrastructure.persistence.po.CouponTemplatePO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CouponTemplateMapper extends BaseMapper<CouponTemplatePO> {
}
