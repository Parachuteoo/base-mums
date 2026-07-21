package com.base.mums.member.domain.point;

import java.util.List;

public interface PointRecordRepository {

    PointRecord save(PointRecord record);

    List<PointRecord> findByUserId(Long userId);

    List<PointRecord> findByMemberId(Long memberId);

    int rebindUser(Long memberId, Long targetUserId);
}
