package com.base.mums.member.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.mums.member.domain.coupon.CouponFlashSale;
import com.base.mums.member.domain.coupon.CouponFlashSaleRepository;
import com.base.mums.member.infrastructure.persistence.converter.CouponFlashSaleConverter;
import com.base.mums.member.infrastructure.persistence.mapper.CouponFlashSaleMapper;
import com.base.mums.member.infrastructure.persistence.po.CouponFlashSalePO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CouponFlashSaleRepositoryImpl implements CouponFlashSaleRepository {

    private final CouponFlashSaleMapper mapper;
    private final CouponFlashSaleConverter converter;

    @Override
    public CouponFlashSale save(CouponFlashSale flashSale) {
        CouponFlashSalePO po = converter.toPO(flashSale);
        if (po.getId() == null) mapper.insert(po); else mapper.updateById(po);
        return converter.toDomain(mapper.selectById(po.getId()));
    }

    @Override
    public Optional<CouponFlashSale> findById(Long id) {
        return Optional.ofNullable(converter.toDomain(mapper.selectById(id)));
    }

    @Override
    public List<CouponFlashSale> findVisible(LocalDateTime now) {
        LambdaQueryWrapper<CouponFlashSalePO> query = new LambdaQueryWrapper<>();
        query.eq(CouponFlashSalePO::getStatus, 1)
                .gt(CouponFlashSalePO::getEndTime, now)
                .orderByAsc(CouponFlashSalePO::getStartTime);
        return converter.toDomainList(mapper.selectList(query));
    }

    @Override
    public List<CouponFlashSale> findAll() {
        LambdaQueryWrapper<CouponFlashSalePO> query = new LambdaQueryWrapper<>();
        query.orderByDesc(CouponFlashSalePO::getCreateTime);
        return converter.toDomainList(mapper.selectList(query));
    }

    @Override
    public int decrementStock(Long id, LocalDateTime now) {
        return mapper.decrementStock(id, now);
    }

    @Override
    public int updateStatus(Long id, Integer status) {
        return mapper.updateStatus(id, status);
    }

    @Override
    public int updateDraft(CouponFlashSale flashSale) {
        return mapper.updateDraft(converter.toPO(flashSale));
    }

    @Override
    public int deleteById(Long id) {
        return mapper.deleteById(id);
    }

    @Override
    public boolean existsOpenByTemplateId(Long templateId, LocalDateTime now) {
        LambdaQueryWrapper<CouponFlashSalePO> query = new LambdaQueryWrapper<>();
        query.eq(CouponFlashSalePO::getTemplateId, templateId)
                .eq(CouponFlashSalePO::getStatus, 1)
                .gt(CouponFlashSalePO::getEndTime, now);
        return mapper.selectCount(query) > 0;
    }
}
