package com.base.mums.ticketing.domain.refund;

import java.util.List;
import java.util.Optional;

public interface RefundRecordRepository {

    RefundRecord save(RefundRecord record);

    Optional<RefundRecord> findById(Long id);

    Optional<RefundRecord> findByIdForUpdate(Long id);

    List<RefundRecord> findByOrderId(Long orderId);

    boolean existsPendingByOrderId(Long orderId);

    long countPage(String status, String keyword);

    List<RefundRecord> findPage(String status, String keyword, long pageNum, long pageSize);
}
