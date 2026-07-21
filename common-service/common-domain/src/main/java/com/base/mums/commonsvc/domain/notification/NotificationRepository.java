package com.base.mums.commonsvc.domain.notification;

import java.util.List;

public interface NotificationRepository {

    Notification save(Notification notification);

    List<Notification> findByUserId(Long userId);

    int countUnread(Long userId);

    int markAsRead(Long id);

    int markAllAsRead(Long userId);
}
