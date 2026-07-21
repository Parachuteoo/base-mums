package com.base.mums.member.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.mums.member.infrastructure.persistence.po.CouponFlashSalePO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

@Mapper
public interface CouponFlashSaleMapper extends BaseMapper<CouponFlashSalePO> {

    @Update("UPDATE coupon_flash_sale SET remaining_stock = remaining_stock - 1, " +
            "version = version + 1, update_time = NOW() " +
            "WHERE id = #{id} AND status = 1 AND deleted = 0 " +
            "AND start_time <= #{now} AND end_time > #{now} AND remaining_stock > 0")
    int decrementStock(@Param("id") Long id, @Param("now") LocalDateTime now);

    @Update("UPDATE coupon_flash_sale SET status = #{status}, version = version + 1, " +
            "update_time = NOW() WHERE id = #{id} AND deleted = 0")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Update("UPDATE coupon_flash_sale SET template_id = #{sale.templateId}, " +
            "activity_name = #{sale.activityName}, start_time = #{sale.startTime}, " +
            "end_time = #{sale.endTime}, total_stock = #{sale.totalStock}, " +
            "remaining_stock = #{sale.totalStock}, per_user_limit = 1, " +
            "status = #{sale.status}, version = version + 1, update_time = NOW() " +
            "WHERE id = #{sale.id} AND status = 0 AND deleted = 0 " +
            "AND remaining_stock = total_stock")
    int updateDraft(@Param("sale") CouponFlashSalePO sale);
}
