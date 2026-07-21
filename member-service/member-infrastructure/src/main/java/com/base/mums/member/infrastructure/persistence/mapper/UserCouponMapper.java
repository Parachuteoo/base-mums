package com.base.mums.member.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.mums.member.infrastructure.persistence.po.UserCouponPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

@Mapper
public interface UserCouponMapper extends BaseMapper<UserCouponPO> {

    @Update("UPDATE user_coupon SET status = 'USED', used_order_no = #{orderNo}, " +
            "used_time = #{usedTime}, update_time = NOW() " +
            "WHERE id = #{id} AND status = 'UNUSED' AND expire_time > #{usedTime} AND deleted = 0")
    int markUsedIfUnused(@Param("id") Long id,
                         @Param("orderNo") String orderNo,
                         @Param("usedTime") LocalDateTime usedTime);

    @Update("UPDATE user_coupon SET status = 'UNUSED', used_order_no = NULL, used_time = NULL, " +
            "update_time = NOW() WHERE id = #{id} AND status = 'USED' " +
            "AND used_order_no = #{orderNo} AND deleted = 0")
    int releaseIfUsedByOrder(@Param("id") Long id, @Param("orderNo") String orderNo);

    @Update("UPDATE user_coupon SET user_id = #{targetUserId}, update_time = NOW() " +
            "WHERE user_id = #{sourceUserId} AND deleted = 0")
    int rebindUser(@Param("sourceUserId") Long sourceUserId,
                   @Param("targetUserId") Long targetUserId);
}
