package com.base.mums.commonsvc.domain.notification;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    private Long id;
    private Long userId;
    private String title;
    private String content;
    private String notificationType;
    private Integer isRead;
    private String refId;
    private LocalDateTime createTime;

    public void markAsRead() {
        this.isRead = 1;
    }
}
