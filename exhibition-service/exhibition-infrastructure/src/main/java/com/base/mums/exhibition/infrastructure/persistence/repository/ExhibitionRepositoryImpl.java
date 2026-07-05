package com.base.mums.exhibition.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.mums.exhibition.domain.exhibition.Exhibition;
import com.base.mums.exhibition.domain.exhibition.ExhibitionRepository;
import com.base.mums.exhibition.infrastructure.persistence.converter.ExhibitionConverter;
import com.base.mums.exhibition.infrastructure.persistence.mapper.ExhibitionMapper;
import com.base.mums.exhibition.infrastructure.persistence.po.ExhibitionPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ExhibitionRepositoryImpl implements ExhibitionRepository {

    private final ExhibitionMapper exhibitionMapper;
    private final ExhibitionConverter exhibitionConverter;

    @Override
    public Exhibition save(Exhibition exhibition) {
        ExhibitionPO po = exhibitionConverter.toPO(exhibition);
        if (po.getId() == null) {
            exhibitionMapper.insert(po);
            po = exhibitionMapper.selectById(po.getId());
        } else {
            exhibitionMapper.updateById(po);
        }
        Exhibition result = exhibitionConverter.toDomain(po);
        if (result.getId() == null) result.setId(po.getId());
        return result;
    }

    @Override
    public Optional<Exhibition> findById(Long id) {
        ExhibitionPO po = exhibitionMapper.selectById(id);
        return Optional.ofNullable(exhibitionConverter.toDomain(po));
    }

    @Override
    public Optional<Exhibition> findByCode(String exhibitionCode) {
        LambdaQueryWrapper<ExhibitionPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExhibitionPO::getExhibitionCode, exhibitionCode);
        ExhibitionPO po = exhibitionMapper.selectOne(wrapper);
        return Optional.ofNullable(exhibitionConverter.toDomain(po));
    }

    @Override
    public List<Exhibition> findList(String keyword, Integer status, Long pageNum, Long pageSize) {
        LambdaQueryWrapper<ExhibitionPO> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(ExhibitionPO::getExhibitionName, keyword)
                    .or().like(ExhibitionPO::getOrganizer, keyword)
                    .or().like(ExhibitionPO::getVenue, keyword));
        }
        if (status != null) {
            wrapper.eq(ExhibitionPO::getStatus, status);
        }
        wrapper.orderByDesc(ExhibitionPO::getCreateTime);
        Page<ExhibitionPO> page = new Page<>(pageNum, pageSize);
        Page<ExhibitionPO> result = exhibitionMapper.selectPage(page, wrapper);
        return exhibitionConverter.toDomainList(result.getRecords());
    }

    @Override
    public long count(String keyword, Integer status) {
        LambdaQueryWrapper<ExhibitionPO> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(ExhibitionPO::getExhibitionName, keyword)
                    .or().like(ExhibitionPO::getOrganizer, keyword)
                    .or().like(ExhibitionPO::getVenue, keyword));
        }
        if (status != null) {
            wrapper.eq(ExhibitionPO::getStatus, status);
        }
        return exhibitionMapper.selectCount(wrapper);
    }

    @Override
    public int updateById(Exhibition exhibition) {
        ExhibitionPO po = exhibitionConverter.toPO(exhibition);
        return exhibitionMapper.updateById(po);
    }

    @Override
    public int deleteById(Long id) {
        return exhibitionMapper.deleteById(id);
    }

    @Override
    public boolean existsByCode(String exhibitionCode) {
        LambdaQueryWrapper<ExhibitionPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExhibitionPO::getExhibitionCode, exhibitionCode);
        return exhibitionMapper.selectCount(wrapper) > 0;
    }

    @Override
    public List<Exhibition> findPublished() {
        LambdaQueryWrapper<ExhibitionPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExhibitionPO::getStatus, 1);
        wrapper.orderByDesc(ExhibitionPO::getStartDate);
        List<ExhibitionPO> poList = exhibitionMapper.selectList(wrapper);
        return exhibitionConverter.toDomainList(poList);
    }
}
