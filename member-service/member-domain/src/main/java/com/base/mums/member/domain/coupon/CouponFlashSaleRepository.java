package com.base.mums.member.domain.coupon;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CouponFlashSaleRepository {

    CouponFlashSale save(CouponFlashSale flashSale);

    Optional<CouponFlashSale> findById(Long id);

    List<CouponFlashSale> findVisible(LocalDateTime now);

    List<CouponFlashSale> findAll();

    int decrementStock(Long id, LocalDateTime now);

    int updateStatus(Long id, Integer status);

    int updateDraft(CouponFlashSale flashSale);

    int deleteById(Long id);

    boolean existsOpenByTemplateId(Long templateId, LocalDateTime now);
}
