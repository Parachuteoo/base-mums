package com.base.mums.commonsvc.app.service.impl;

import com.base.mums.commonsvc.app.assembler.NotificationAssembler;
import com.base.mums.commonsvc.app.dto.NotificationDTO;
import com.base.mums.commonsvc.app.service.NotificationService;
import com.base.mums.commonsvc.domain.notification.Notification;
import com.base.mums.commonsvc.domain.notification.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationAssembler notificationAssembler;

    @Override
    public void create(Long userId, String title, String content, String type) {
        Notification notification = Notification.builder()
                .userId(userId)
                .title(title)
                .content(content)
                .notificationType(type)
                .isRead(0)
                .createTime(LocalDateTime.now())
                .build();
        notificationRepository.save(notification);
        log.info("Notification created: userId={}, title={}, type={}", userId, title, type);
    }

    @Override
    public List<NotificationDTO> findByUserId(Long userId) {
        List<Notification> notifications = notificationRepository.findByUserId(userId);
        return notificationAssembler.toDTOList(notifications);
    }

    @Override
    public void markAsRead(Long id) {
        notificationRepository.markAsRead(id);
    }

    @Override
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsRead(userId);
    }

    @Override
    public int getUnreadCount(Long userId) {
        return notificationRepository.countUnread(userId);
    }
}
