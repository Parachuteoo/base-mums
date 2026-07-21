package com.base.mums.member.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.mums.member.domain.coupon.CouponTemplate;
import com.base.mums.member.domain.coupon.CouponTemplateRepository;
import com.base.mums.member.infrastructure.persistence.converter.CouponTemplateConverter;
import com.base.mums.member.infrastructure.persistence.mapper.CouponTemplateMapper;
import com.base.mums.member.infrastructure.persistence.po.CouponTemplatePO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CouponTemplateRepositoryImpl implements CouponTemplateRepository {

    private final CouponTemplateMapper couponTemplateMapper;
    private final CouponTemplateConverter couponTemplateConverter;

    @Override
    public CouponTemplate save(CouponTemplate template) {
        CouponTemplatePO po = couponTemplateConverter.toPO(template);
        if (po.getId() == null) {
            couponTemplateMapper.insert(po);
            po = couponTemplateMapper.selectById(po.getId());
        } else {
            couponTemplateMapper.updateById(po);
        }
        CouponTemplate result = couponTemplateConverter.toDomain(po);
        if (po.getId() != null && result.getId() == null) result.setId(po.getId());
        return result;
    }

    @Override
    public Optional<CouponTemplate> findById(Long id) {
        CouponTemplatePO po = couponTemplateMapper.selectById(id);
        return Optional.ofNullable(couponTemplateConverter.toDomain(po));
    }

    @Override
    public Optional<CouponTemplate> findByIdIncludingDeleted(Long id) {
        CouponTemplatePO po = couponTemplateMapper.selectIncludingDeleted(id);
        return Optional.ofNullable(couponTemplateConverter.toDomain(po));
    }

    @Override
    public List<CouponTemplate> findAll() {
        LambdaQueryWrapper<CouponTemplatePO> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(CouponTemplatePO::getCreateTime);
        List<CouponTemplatePO> poList = couponTemplateMapper.selectList(wrapper);
        return couponTemplateConverter.toDomainList(poList);
    }

    @Override
    public int updateById(CouponTemplate template) {
        CouponTemplatePO po = couponTemplateConverter.toPO(template);
        return couponTemplateMapper.updateById(po);
    }

    @Override
    public int deleteById(Long id) {
        return couponTemplateMapper.deleteById(id);
    }
}
