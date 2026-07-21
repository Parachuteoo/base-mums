package com.base.mums.member.adapter.controller;

import com.base.mums.common.core.result.Result;
import com.base.mums.common.security.annotation.RequiresPermission;
import com.base.mums.common.security.context.UserContextHolder;
import com.base.mums.member.app.dto.CouponFlashSaleDTO;
import com.base.mums.member.app.dto.CouponFlashSaleClaimDTO;
import com.base.mums.member.app.dto.CouponFlashSaleCreateCommand;
import com.base.mums.member.app.service.CouponFlashSaleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/coupon/flash-sales")
public class CouponFlashSaleController {

    private final CouponFlashSaleService flashSaleService;

    @GetMapping("/active")
    public Result<List<CouponFlashSaleDTO>> active() {
        return Result.ok(flashSaleService.listVisible());
    }

    @GetMapping
    @RequiresPermission("coupon:manage")
    public Result<List<CouponFlashSaleDTO>> all() {
        return Result.ok(flashSaleService.listAll());
    }

    @PostMapping
    @RequiresPermission("coupon:manage")
    public Result<CouponFlashSaleDTO> create(@RequestBody @Valid CouponFlashSaleCreateCommand command) {
        return Result.ok(flashSaleService.create(command));
    }

    @PutMapping("/{id}")
    @RequiresPermission("coupon:manage")
    public Result<CouponFlashSaleDTO> update(@PathVariable Long id,
                                             @RequestBody @Valid CouponFlashSaleCreateCommand command) {
        return Result.ok(flashSaleService.update(id, command));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("coupon:manage")
    public Result<Void> delete(@PathVariable Long id) {
        flashSaleService.delete(id);
        return Result.ok();
    }

    @PutMapping("/{id}/status")
    @RequiresPermission("coupon:manage")
    public Result<CouponFlashSaleDTO> setStatus(@PathVariable Long id,
                                                @RequestParam Integer status) {
        return Result.ok(flashSaleService.setStatus(id, status));
    }

    @PostMapping("/{id}/claim")
    public Result<CouponFlashSaleClaimDTO> claim(@PathVariable Long id) {
        return Result.ok(flashSaleService.claim(id, UserContextHolder.getCurrentUserId()));
    }
}
