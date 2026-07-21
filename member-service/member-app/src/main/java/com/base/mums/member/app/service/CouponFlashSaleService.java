package com.base.mums.member.app.service;

import com.base.mums.member.app.dto.CouponFlashSaleDTO;
import com.base.mums.member.app.dto.CouponFlashSaleClaimDTO;
import com.base.mums.member.app.dto.CouponFlashSaleCreateCommand;

import java.util.List;

public interface CouponFlashSaleService {

    List<CouponFlashSaleDTO> listVisible();

    List<CouponFlashSaleDTO> listAll();

    CouponFlashSaleClaimDTO claim(Long flashSaleId, Long userId);

    CouponFlashSaleDTO create(CouponFlashSaleCreateCommand command);

    CouponFlashSaleDTO update(Long flashSaleId, CouponFlashSaleCreateCommand command);

    void delete(Long flashSaleId);

    CouponFlashSaleDTO setStatus(Long flashSaleId, Integer status);
}
