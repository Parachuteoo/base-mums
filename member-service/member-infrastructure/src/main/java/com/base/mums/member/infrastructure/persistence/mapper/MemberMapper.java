package com.base.mums.member.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.mums.member.infrastructure.persistence.po.MemberPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface MemberMapper extends BaseMapper<MemberPO> {

    @Update("UPDATE member SET total_points = #{totalPoints}, available_points = #{availablePoints}, update_time = NOW() WHERE user_id = #{userId} AND deleted = 0")
    int updatePoints(@Param("userId") Long userId, @Param("totalPoints") int totalPoints, @Param("availablePoints") int availablePoints);

    @Update("UPDATE member SET available_points = available_points - #{points}, update_time = NOW() " +
            "WHERE user_id = #{userId} AND deleted = 0 AND available_points >= #{points}")
    int spendAvailablePoints(@Param("userId") Long userId, @Param("points") int points);

    @Update("UPDATE member SET level = #{level}, update_time = NOW() WHERE user_id = #{userId} AND deleted = 0")
    int updateLevel(@Param("userId") Long userId, @Param("level") String level);

    @Update("UPDATE member SET user_id = -id, deleted = 1, update_time = NOW() " +
            "WHERE id = #{memberId} AND deleted = 0")
    int archiveById(@Param("memberId") Long memberId);
}
