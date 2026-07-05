package com.base.mums.member.infrastructure.persistence.converter;

import com.base.mums.member.domain.coupon.UserCoupon;
import com.base.mums.member.infrastructure.persistence.po.UserCouponPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserCouponConverter {

    UserCouponConverter INSTANCE = Mappers.getMapper(UserCouponConverter.class);

    UserCoupon toDomain(UserCouponPO po);

    UserCouponPO toPO(UserCoupon domain);

    List<UserCoupon> toDomainList(List<UserCouponPO> poList);

    List<UserCouponPO> toPOList(List<UserCoupon> domainList);
}
