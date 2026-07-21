package com.base.mums.member.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.mums.member.domain.card.CardType;
import com.base.mums.member.domain.card.MemberCardEntitlement;
import com.base.mums.member.domain.card.MemberCardEntitlementRepository;
import com.base.mums.member.infrastructure.persistence.mapper.MemberCardEntitlementMapper;
import com.base.mums.member.infrastructure.persistence.po.MemberCardEntitlementPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class MemberCardEntitlementRepositoryImpl implements MemberCardEntitlementRepository {
    private final MemberCardEntitlementMapper mapper;

    @Override
    public List<MemberCardEntitlement> findByMemberId(Long memberId) {
        LambdaQueryWrapper<MemberCardEntitlementPO> query = new LambdaQueryWrapper<>();
        query.eq(MemberCardEntitlementPO::getMemberId, memberId)
                .orderByAsc(MemberCardEntitlementPO::getCardType);
        return mapper.selectList(query).stream().map(this::toDomain).toList();
    }

    @Override
    public List<MemberCardEntitlement> saveAll(List<MemberCardEntitlement> cards) {
        List<MemberCardEntitlement> saved = new ArrayList<>();
        for (MemberCardEntitlement card : cards) {
            MemberCardEntitlementPO po = toPO(card);
            if (po.getId() == null) mapper.insert(po);
            else mapper.updateById(po);
            saved.add(toDomain(po));
        }
        return saved;
    }

    private MemberCardEntitlement toDomain(MemberCardEntitlementPO po) {
        return MemberCardEntitlement.builder()
                .id(po.getId())
                .memberId(po.getMemberId())
                .cardType(CardType.fromCode(po.getCardType()))
                .serviceStartAt(po.getServiceStartAt())
                .expireAt(po.getExpireAt())
                .createTime(po.getCreateTime())
                .updateTime(po.getUpdateTime())
                .build();
    }

    private MemberCardEntitlementPO toPO(MemberCardEntitlement card) {
        MemberCardEntitlementPO po = new MemberCardEntitlementPO();
        po.setId(card.getId());
        po.setMemberId(card.getMemberId());
        po.setCardType(card.getCardType().name());
        po.setServiceStartAt(card.getServiceStartAt());
        po.setExpireAt(card.getExpireAt());
        po.setCreateTime(card.getCreateTime());
        po.setUpdateTime(card.getUpdateTime());
        return po;
    }
}
