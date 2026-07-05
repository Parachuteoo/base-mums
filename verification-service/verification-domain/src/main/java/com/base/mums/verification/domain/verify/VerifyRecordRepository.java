package com.base.mums.verification.domain.verify;

import java.util.List;

public interface VerifyRecordRepository {

    VerifyRecord save(VerifyRecord record);

    List<VerifyRecord> findByTicketNo(String ticketNo);

    List<VerifyRecord> findByDeviceIdAndDate(String deviceId, String date);

    long countByDate(String date);
}
