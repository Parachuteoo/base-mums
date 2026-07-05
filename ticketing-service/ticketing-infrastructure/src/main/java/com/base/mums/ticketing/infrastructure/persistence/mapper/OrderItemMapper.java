package com.base.mums.ticketing.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.mums.ticketing.infrastructure.persistence.po.OrderItemPO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItemPO> {

    @Insert("<script>INSERT INTO order_item (id, order_id, order_no, ticket_type, unit_price, quantity, subtotal, create_time, update_time, deleted) VALUES " +
            "<foreach collection='list' item='item' separator=','>" +
            "(#{item.id}, #{item.orderId}, #{item.orderNo}, #{item.ticketType}, #{item.unitPrice}, #{item.quantity}, #{item.subtotal}, NOW(), NOW(), 0)" +
            "</foreach></script>")
    void batchInsert(List<OrderItemPO> items);
}
