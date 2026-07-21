package com.base.mums.member.domain.member;

import java.util.Optional;
import java.util.List;

public interface MemberRepository {

    Member save(Member member);

    Optional<Member> findByUserId(Long userId);
    Optional<Member> findById(Long memberId);
    List<Member> findAll();

    int updatePoints(Long userId, int totalPoints, int availablePoints);

    int spendAvailablePoints(Long userId, int points);

    int updateLevel(Long userId, String level);

    int archiveById(Long memberId);
}
