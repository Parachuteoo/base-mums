package com.base.mums.member.domain.maintenance;

import java.util.List;

public interface MemberMaintenanceRecordRepository {
    MemberMaintenanceRecord save(MemberMaintenanceRecord record);
    List<MemberMaintenanceRecord> findByMemberId(Long memberId);
}
