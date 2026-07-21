package com.base.mums.member.domain.card;

import java.util.List;

public interface MemberCardEntitlementRepository {
    List<MemberCardEntitlement> findByMemberId(Long memberId);
    List<MemberCardEntitlement> saveAll(List<MemberCardEntitlement> cards);
}
