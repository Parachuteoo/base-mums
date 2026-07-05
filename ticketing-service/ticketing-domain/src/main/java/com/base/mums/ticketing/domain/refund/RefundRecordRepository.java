package com.base.mums.ticketing.domain.refund;

import java.util.List;
import java.util.Optional;

public interface RefundRecordRepository {

    RefundRecord save(RefundRecord record);

    Optional<RefundRecord> findById(Long id);

    List<RefundRecord> findByOrderId(Long orderId);
}
