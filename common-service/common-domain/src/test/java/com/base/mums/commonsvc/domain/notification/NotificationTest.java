package com.base.mums.commonsvc.domain.notification;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Notification 通知领域实体")
class NotificationTest {

    @Test
    @DisplayName("markAsRead → isRead 设置为 1")
    void markAsReadSetsIsReadToOne() {
        Notification notification = Notification.builder()
                .id(1L)
                .isRead(0)
                .build();

        notification.markAsRead();

        assertThat(notification.getIsRead()).isEqualTo(1);
    }

    @Test
    @DisplayName("已读的通知 markAsRead 仍为 1")
    void markAsReadOnAlreadyRead() {
        Notification notification = Notification.builder()
                .id(1L)
                .isRead(1)
                .build();

        notification.markAsRead();

        assertThat(notification.getIsRead()).isEqualTo(1);
    }
}
