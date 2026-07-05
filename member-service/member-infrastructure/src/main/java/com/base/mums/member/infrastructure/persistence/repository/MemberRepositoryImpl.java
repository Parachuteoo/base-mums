package com.base.mums.member.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.mums.member.domain.member.Member;
import com.base.mums.member.domain.member.MemberRepository;
import com.base.mums.member.infrastructure.persistence.converter.MemberConverter;
import com.base.mums.member.infrastructure.persistence.mapper.MemberMapper;
import com.base.mums.member.infrastructure.persistence.po.MemberPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MemberRepositoryImpl implements MemberRepository {

    private final MemberMapper memberMapper;
    private final MemberConverter memberConverter;

    @Override
    public Member save(Member member) {
        MemberPO po = memberConverter.toPO(member);
        if (po.getId() == null) {
            memberMapper.insert(po);
            po = memberMapper.selectById(po.getId());
        } else {
            memberMapper.updateById(po);
        }
        Member result = memberConverter.toDomain(po);
        if (po.getId() != null && result.getId() == null) result.setId(po.getId());
        return result;
    }

    @Override
    public Optional<Member> findByUserId(Long userId) {
        LambdaQueryWrapper<MemberPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberPO::getUserId, userId);
        MemberPO po = memberMapper.selectOne(wrapper);
        return Optional.ofNullable(memberConverter.toDomain(po));
    }

    @Override
    public int updatePoints(Long userId, int totalPoints, int availablePoints) {
        return memberMapper.updatePoints(userId, totalPoints, availablePoints);
    }

    @Override
    public int updateLevel(Long userId, String level) {
        return memberMapper.updateLevel(userId, level);
    }
}
