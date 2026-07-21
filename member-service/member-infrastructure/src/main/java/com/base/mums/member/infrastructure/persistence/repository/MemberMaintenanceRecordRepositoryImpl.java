package com.base.mums.member.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.mums.member.domain.maintenance.MemberMaintenanceRecord;
import com.base.mums.member.domain.maintenance.MemberMaintenanceRecordRepository;
import com.base.mums.member.infrastructure.persistence.mapper.MemberMaintenanceRecordMapper;
import com.base.mums.member.infrastructure.persistence.po.MemberMaintenanceRecordPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class MemberMaintenanceRecordRepositoryImpl implements MemberMaintenanceRecordRepository {
    private final MemberMaintenanceRecordMapper mapper;

    @Override
    public MemberMaintenanceRecord save(MemberMaintenanceRecord record) {
        MemberMaintenanceRecordPO po = toPO(record);
        mapper.insert(po);
        return toDomain(po);
    }

    @Override
    public List<MemberMaintenanceRecord> findByMemberId(Long memberId) {
        LambdaQueryWrapper<MemberMaintenanceRecordPO> query = new LambdaQueryWrapper<>();
        query.eq(MemberMaintenanceRecordPO::getMemberId, memberId)
                .orderByDesc(MemberMaintenanceRecordPO::getCreateTime);
        return mapper.selectList(query).stream().map(this::toDomain).toList();
    }

    private MemberMaintenanceRecordPO toPO(MemberMaintenanceRecord record) {
        MemberMaintenanceRecordPO po = new MemberMaintenanceRecordPO();
        po.setId(record.getId());
        po.setMemberId(record.getMemberId());
        po.setOperatorId(record.getOperatorId());
        po.setActionType(record.getActionType());
        po.setReason(record.getReason());
        po.setBeforeSnapshot(record.getBeforeSnapshot());
        po.setAfterSnapshot(record.getAfterSnapshot());
        po.setCreateTime(record.getCreateTime());
        return po;
    }

    private MemberMaintenanceRecord toDomain(MemberMaintenanceRecordPO po) {
        return MemberMaintenanceRecord.builder()
                .id(po.getId()).memberId(po.getMemberId()).operatorId(po.getOperatorId())
                .actionType(po.getActionType()).reason(po.getReason())
                .beforeSnapshot(po.getBeforeSnapshot()).afterSnapshot(po.getAfterSnapshot())
                .createTime(po.getCreateTime()).build();
    }
}
