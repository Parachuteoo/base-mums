package com.base.mums.member.infrastructure.persistence.converter;

import com.base.mums.member.domain.coupon.CouponTemplate;
import com.base.mums.member.infrastructure.persistence.po.CouponTemplatePO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CouponTemplateConverter {

    CouponTemplateConverter INSTANCE = Mappers.getMapper(CouponTemplateConverter.class);

    CouponTemplate toDomain(CouponTemplatePO po);

    CouponTemplatePO toPO(CouponTemplate domain);

    List<CouponTemplate> toDomainList(List<CouponTemplatePO> poList);

    List<CouponTemplatePO> toPOList(List<CouponTemplate> domainList);
}
