package com.base.mums.commonsvc.app.assembler;

import com.base.mums.commonsvc.app.dto.NotificationDTO;
import com.base.mums.commonsvc.domain.notification.Notification;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface NotificationAssembler {

    @Mapping(source = "notificationType", target = "type")
    NotificationDTO toDTO(Notification notification);

    List<NotificationDTO> toDTOList(List<Notification> notifications);
}
