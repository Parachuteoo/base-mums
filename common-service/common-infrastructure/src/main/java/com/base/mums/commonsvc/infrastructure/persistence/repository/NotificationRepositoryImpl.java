package com.base.mums.commonsvc.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.mums.commonsvc.domain.notification.Notification;
import com.base.mums.commonsvc.domain.notification.NotificationRepository;
import com.base.mums.commonsvc.infrastructure.persistence.converter.NotificationConverter;
import com.base.mums.commonsvc.infrastructure.persistence.mapper.NotificationMapper;
import com.base.mums.commonsvc.infrastructure.persistence.po.NotificationPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class NotificationRepositoryImpl implements NotificationRepository {

    private final NotificationMapper notificationMapper;
    private final NotificationConverter notificationConverter;

    @Override
    public Notification save(Notification notification) {
        NotificationPO po = notificationConverter.toPO(notification);
        notificationMapper.insert(po);
        Notification result = notificationConverter.toDomain(po);
        if (po.getId() != null && result.getId() == null) {
            result.setId(po.getId());
        }
        return result;
    }

    @Override
    public List<Notification> findByUserId(Long userId) {
        LambdaQueryWrapper<NotificationPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NotificationPO::getUserId, userId)
                .orderByDesc(NotificationPO::getCreateTime);
        List<NotificationPO> poList = notificationMapper.selectList(wrapper);
        return notificationConverter.toDomainList(poList);
    }

    @Override
    public int countUnread(Long userId) {
        LambdaQueryWrapper<NotificationPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NotificationPO::getUserId, userId)
                .eq(NotificationPO::getIsRead, 0);
        Long count = notificationMapper.selectCount(wrapper);
        return count != null ? count.intValue() : 0;
    }

    @Override
    public int markAsRead(Long id) {
        return notificationMapper.markAsRead(id);
    }

    @Override
    public int markAllAsRead(Long userId) {
        return notificationMapper.markAllAsRead(userId);
    }
}
