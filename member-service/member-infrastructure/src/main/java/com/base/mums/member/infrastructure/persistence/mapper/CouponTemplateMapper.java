package com.base.mums.member.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.mums.member.infrastructure.persistence.po.CouponTemplatePO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CouponTemplateMapper extends BaseMapper<CouponTemplatePO> {

    @Select("SELECT * FROM coupon_template WHERE id = #{id} LIMIT 1")
    CouponTemplatePO selectIncludingDeleted(@Param("id") Long id);
}
