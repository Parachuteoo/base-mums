package com.base.mums.member.domain.coupon;

import java.util.List;
import java.util.Optional;

public interface CouponTemplateRepository {

    CouponTemplate save(CouponTemplate template);

    Optional<CouponTemplate> findById(Long id);

    /**
     * 读取已归档模板，仅用于解释已经发放的用户券。
     * 新发券、积分兑换和秒杀活动不得使用这个查询绕过逻辑删除。
     */
    Optional<CouponTemplate> findByIdIncludingDeleted(Long id);

    List<CouponTemplate> findAll();

    int updateById(CouponTemplate template);

    int deleteById(Long id);
}
