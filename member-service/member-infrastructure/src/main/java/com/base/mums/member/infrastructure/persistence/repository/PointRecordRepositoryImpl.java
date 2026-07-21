package com.base.mums.member.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.mums.member.domain.point.PointRecord;
import com.base.mums.member.domain.point.PointRecordRepository;
import com.base.mums.member.infrastructure.persistence.converter.PointRecordConverter;
import com.base.mums.member.infrastructure.persistence.mapper.PointRecordMapper;
import com.base.mums.member.infrastructure.persistence.po.PointRecordPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PointRecordRepositoryImpl implements PointRecordRepository {

    private final PointRecordMapper pointRecordMapper;
    private final PointRecordConverter pointRecordConverter;

    @Override
    public PointRecord save(PointRecord record) {
        PointRecordPO po = pointRecordConverter.toPO(record);
        pointRecordMapper.insert(po);
        return pointRecordConverter.toDomain(po);
    }

    @Override
    public List<PointRecord> findByUserId(Long userId) {
        LambdaQueryWrapper<PointRecordPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointRecordPO::getUserId, userId);
        wrapper.orderByDesc(PointRecordPO::getCreateTime);
        List<PointRecordPO> poList = pointRecordMapper.selectList(wrapper);
        return pointRecordConverter.toDomainList(poList);
    }

    @Override
    public List<PointRecord> findByMemberId(Long memberId) {
        LambdaQueryWrapper<PointRecordPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointRecordPO::getMemberId, memberId);
        wrapper.orderByDesc(PointRecordPO::getCreateTime);
        List<PointRecordPO> poList = pointRecordMapper.selectList(wrapper);
        return pointRecordConverter.toDomainList(poList);
    }

    @Override
    public int rebindUser(Long memberId, Long targetUserId) {
        return pointRecordMapper.rebindUser(memberId, targetUserId);
    }
}
