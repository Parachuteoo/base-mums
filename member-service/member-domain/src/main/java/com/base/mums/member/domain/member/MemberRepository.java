package com.base.mums.member.domain.member;

import java.util.Optional;

public interface MemberRepository {

    Member save(Member member);

    Optional<Member> findByUserId(Long userId);

    int updatePoints(Long userId, int totalPoints, int availablePoints);

    int updateLevel(Long userId, String level);
}
