package com.base.mums.member.infrastructure.persistence.converter;

import com.base.mums.member.domain.coupon.CouponFlashSale;
import com.base.mums.member.infrastructure.persistence.po.CouponFlashSalePO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CouponFlashSaleConverter {

    CouponFlashSale toDomain(CouponFlashSalePO po);

    CouponFlashSalePO toPO(CouponFlashSale domain);

    List<CouponFlashSale> toDomainList(List<CouponFlashSalePO> poList);
}
