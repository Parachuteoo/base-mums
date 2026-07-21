package com.base.mums.verification.adapter.controller;

import com.base.mums.common.core.result.Result;
import com.base.mums.common.security.annotation.RequiresPermission;
import com.base.mums.common.security.context.UserContextHolder;
import com.base.mums.verification.app.dto.*;
import com.base.mums.verification.app.service.OccupancyService;
import com.base.mums.verification.app.service.QrCodeService;
import com.base.mums.verification.app.service.VerificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class VerificationController {

    private final VerificationService verificationService;
    private final QrCodeService qrCodeService;
    private final OccupancyService occupancyService;

    @PostMapping("/api/verify/check")
    @RequiresPermission("verify:list")
    public Result<VerifyResultDTO> check(@RequestBody @Valid VerifyCommand cmd) {
        VerifyResultDTO result = verificationService.verifyQrCode(cmd, UserContextHolder.getCurrentUserId());
        return result.isSuccess() ? Result.ok(result) : Result.fail(400, result.getMessage());
    }

    @PostMapping("/api/verify/force")
    @RequiresPermission("verify:list")
    public Result<VerifyResultDTO> force(@RequestBody @Valid ForceVerifyCommand cmd) {
        return Result.ok(verificationService.forceVerify(cmd, UserContextHolder.getCurrentUserId()));
    }

    @GetMapping("/api/verify/occupancy/{exhibitionId}")
    @RequiresPermission("verify:list")
    public Result<List<OccupancyDTO>> occupancy(@PathVariable Long exhibitionId) {
        return Result.ok(occupancyService.getOccupancyByExhibition(exhibitionId));
    }

    @PostMapping("/api/verify/exit")
    @RequiresPermission("verify:list")
    public Result<Integer> registerExit(@RequestBody @Valid OccupancyExitCommand cmd) {
        return Result.ok(verificationService.registerExit(cmd, UserContextHolder.getCurrentUserId()));
    }

    @GetMapping("/api/qrcode/generate/{ticketNo}")
    public Result<QrPayloadDTO> generateQr(@PathVariable String ticketNo) {
        return Result.ok(qrCodeService.generateQrPayload(ticketNo, UserContextHolder.getCurrentUserId()));
    }

    @GetMapping(value = "/api/qrcode/generate", params = "ticket_no")
    public Result<QrPayloadDTO> generateQrByParam(@RequestParam("ticket_no") String ticketNo) {
        return Result.ok(qrCodeService.generateQrPayload(ticketNo, UserContextHolder.getCurrentUserId()));
    }

    @GetMapping("/api/qrcode/refresh/{ticketNo}")
    public Result<QrPayloadDTO> refreshQr(@PathVariable String ticketNo) {
        return Result.ok(qrCodeService.refreshQrPayload(ticketNo, UserContextHolder.getCurrentUserId()));
    }
}
