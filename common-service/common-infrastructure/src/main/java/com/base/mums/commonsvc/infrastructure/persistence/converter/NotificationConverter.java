package com.base.mums.commonsvc.infrastructure.persistence.converter;

import com.base.mums.commonsvc.domain.notification.Notification;
import com.base.mums.commonsvc.infrastructure.persistence.po.NotificationPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface NotificationConverter {

    NotificationConverter INSTANCE = Mappers.getMapper(NotificationConverter.class);

    Notification toDomain(NotificationPO po);

    NotificationPO toPO(Notification domain);

    List<Notification> toDomainList(List<NotificationPO> poList);
}
