package com.base.mums.member.domain.coupon;

import java.util.List;
import java.util.Optional;

public interface CouponTemplateRepository {

    CouponTemplate save(CouponTemplate template);

    Optional<CouponTemplate> findById(Long id);

    List<CouponTemplate> findAll();

    int updateById(CouponTemplate template);

    int deleteById(Long id);
}
