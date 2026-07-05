package com.base.mums.member.app.assembler;

import com.base.mums.member.app.dto.CouponTemplateDTO;
import com.base.mums.member.app.dto.CouponTemplateCreateCommand;
import com.base.mums.member.domain.coupon.CouponTemplate;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CouponTemplateAssembler {

    CouponTemplate toDomain(CouponTemplateCreateCommand cmd);

    CouponTemplateDTO toDTO(CouponTemplate template);

    List<CouponTemplateDTO> toDTOList(List<CouponTemplate> templates);
}
