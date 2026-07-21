package com.base.mums.commonsvc.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.mums.commonsvc.infrastructure.persistence.po.NotificationPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface NotificationMapper extends BaseMapper<NotificationPO> {

    @Update("UPDATE notification SET is_read=1 WHERE id=#{id}")
    int markAsRead(Long id);

    @Update("UPDATE notification SET is_read=1 WHERE user_id=#{userId}")
    int markAllAsRead(Long userId);
}
