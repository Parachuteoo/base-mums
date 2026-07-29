package com.base.mums.member.infrastructure.persistence.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface CouponFlashSaleRecordMapper {

    @Insert("INSERT IGNORE INTO coupon_flash_sale_record " +
            "(id, activity_id, user_id, claim_time, create_time, update_time, deleted) " +
            "VALUES (#{id}, #{activityId}, #{userId}, #{claimTime}, NOW(), NOW(), 0)")
    int reserve(@Param("id") Long id,
                @Param("activityId") Long activityId,
                @Param("userId") Long userId,
                @Param("claimTime") LocalDateTime claimTime);

    @Update("UPDATE coupon_flash_sale_record SET user_coupon_id = #{userCouponId}, update_time = NOW() " +
            "WHERE activity_id = #{activityId} AND user_id = #{userId} AND deleted = 0")
    int attachCoupon(@Param("activityId") Long activityId,
                     @Param("userId") Long userId,
                     @Param("userCouponId") Long userCouponId);

    @Select("SELECT user_id FROM coupon_flash_sale_record " +
            "WHERE activity_id = #{activityId} AND deleted = 0")
    List<Long> findClaimedUserIds(@Param("activityId") Long activityId);

    @Update("UPDATE coupon_flash_sale_record SET user_id = #{targetUserId}, update_time = NOW() " +
            "WHERE user_id = #{sourceUserId} AND deleted = 0")
    int rebindUser(@Param("sourceUserId") Long sourceUserId,
                   @Param("targetUserId") Long targetUserId);
}
