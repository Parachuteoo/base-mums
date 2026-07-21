package com.base.mums.ticketing.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.mums.ticketing.infrastructure.persistence.po.TicketPO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface TicketMapper extends BaseMapper<TicketPO> {

    @Insert("<script>INSERT INTO ticket (id, ticket_no, order_id, order_no, order_item_id, user_id, exhibition_id, slot_id, ticket_type, price, verify_status, create_time, update_time, deleted) VALUES " +
            "<foreach collection='list' item='t' separator=','>" +
            "(#{t.id}, #{t.ticketNo}, #{t.orderId}, #{t.orderNo}, #{t.orderItemId}, #{t.userId}, #{t.exhibitionId}, #{t.slotId}, #{t.ticketType}, #{t.price}, 'UNUSED', NOW(), NOW(), 0)" +
            "</foreach></script>")
    void batchInsert(List<TicketPO> tickets);

    @Update("<script>UPDATE ticket SET verify_status = #{verifyStatus}, verify_time = NOW(), verify_device_id = #{deviceId}, update_time = NOW() WHERE ticket_no IN " +
            "<foreach collection='ticketNos' item='no' open='(' close=')' separator=','>#{no}</foreach></script>")
    int batchUpdateByVerifyStatus(List<String> ticketNos, String verifyStatus, String deviceId);

    @Update("UPDATE ticket SET verify_status = 'USED', verify_time = NOW(), " +
            "verify_device_id = #{deviceId}, update_time = NOW() " +
            "WHERE ticket_no = #{ticketNo} AND verify_status = 'UNUSED' AND deleted = 0")
    int markVerifiedIfUnused(@Param("ticketNo") String ticketNo,
                             @Param("deviceId") String deviceId);
}
