package com.base.mums.member.app.assembler;

import com.base.mums.member.app.dto.UserCouponDTO;
import com.base.mums.member.domain.coupon.UserCoupon;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserCouponAssembler {

    UserCouponDTO toDTO(UserCoupon coupon);

    List<UserCouponDTO> toDTOList(List<UserCoupon> coupons);
}
