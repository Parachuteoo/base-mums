package com.base.mums.guide.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.mums.guide.domain.guide.Guide;
import com.base.mums.guide.domain.guide.GuideRepository;
import com.base.mums.guide.infrastructure.persistence.converter.GuideConverter;
import com.base.mums.guide.infrastructure.persistence.mapper.GuideMapper;
import com.base.mums.guide.infrastructure.persistence.po.GuidePO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GuideRepositoryImpl implements GuideRepository {

    private final GuideMapper guideMapper;
    private final GuideConverter guideConverter;

    @Override
    public Guide save(Guide guide) {
        GuidePO po = guideConverter.toPO(guide);
        if (po.getId() == null) {
            guideMapper.insert(po);
            po = guideMapper.selectById(po.getId());
        } else {
            guideMapper.updateById(po);
        }
        Guide result = guideConverter.toDomain(po);
        if (po.getId() != null && result.getId() == null) result.setId(po.getId());
        return result;
    }

    @Override
    public Guide findById(Long id) {
        GuidePO po = guideMapper.selectById(id);
        return guideConverter.toDomain(po);
    }

    @Override
    public List<Guide> findList(String keyword, Integer status, int pageNum, int pageSize) {
        LambdaQueryWrapper<GuidePO> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(GuidePO::getName, keyword)
                    .or().like(GuidePO::getBio, keyword)
                    .or().like(GuidePO::getLanguages, keyword));
        }
        if (status != null) {
            wrapper.eq(GuidePO::getStatus, status);
        }
        wrapper.orderByDesc(GuidePO::getCreateTime);
        Page<GuidePO> page = new Page<>(pageNum, pageSize);
        Page<GuidePO> result = guideMapper.selectPage(page, wrapper);
        return guideConverter.toDomainList(result.getRecords());
    }

    @Override
    public long count(String keyword, Integer status) {
        LambdaQueryWrapper<GuidePO> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(GuidePO::getName, keyword)
                    .or().like(GuidePO::getBio, keyword)
                    .or().like(GuidePO::getLanguages, keyword));
        }
        if (status != null) {
            wrapper.eq(GuidePO::getStatus, status);
        }
        return guideMapper.selectCount(wrapper);
    }

    @Override
    public int updateById(Guide guide) {
        GuidePO po = guideConverter.toPO(guide);
        return guideMapper.updateById(po);
    }

    @Override
    public int deleteById(Long id) {
        return guideMapper.deleteById(id);
    }

    @Override
    public int updateRating(Long id, BigDecimal newRating, int newCount) {
        LambdaUpdateWrapper<GuidePO> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(GuidePO::getId, id)
                .set(GuidePO::getRating, newRating)
                .set(GuidePO::getReviewCount, newCount);
        return guideMapper.update(new GuidePO(), wrapper);
    }
}
