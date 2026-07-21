package com.base.mums.member.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.mums.member.infrastructure.persistence.po.PointRecordPO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface PointRecordMapper extends BaseMapper<PointRecordPO> {

    @Insert("<script>" +
            "INSERT INTO point_record (id, user_id, member_id, points, type, ref_id, remark, create_time) VALUES " +
            "<foreach collection='list' item='item' separator=','>" +
            "(#{item.id}, #{item.userId}, #{item.memberId}, #{item.points}, #{item.type}, #{item.refId}, #{item.remark}, #{item.createTime})" +
            "</foreach>" +
            "</script>")
    int batchInsert(@Param("list") List<PointRecordPO> list);

    @Update("UPDATE point_record SET user_id = #{targetUserId} WHERE member_id = #{memberId}")
    int rebindUser(@Param("memberId") Long memberId, @Param("targetUserId") Long targetUserId);
}
