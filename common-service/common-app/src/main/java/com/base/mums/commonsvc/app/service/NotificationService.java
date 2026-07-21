package com.base.mums.commonsvc.app.service;

import com.base.mums.commonsvc.app.dto.NotificationDTO;

import java.util.List;

public interface NotificationService {

    void create(Long userId, String title, String content, String type);

    List<NotificationDTO> findByUserId(Long userId);

    void markAsRead(Long id);

    void markAllAsRead(Long userId);

    int getUnreadCount(Long userId);
}
