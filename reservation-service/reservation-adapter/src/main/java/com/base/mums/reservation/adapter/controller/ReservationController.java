package com.base.mums.reservation.adapter.controller;

import com.base.mums.common.core.result.Result;
import com.base.mums.reservation.app.dto.ReserveCommand;
import com.base.mums.reservation.app.dto.ReserveResultDTO;
import com.base.mums.reservation.app.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reservation")
public class ReservationController {

    private final ReservationService reservationService;

    /** 预约库存预扣（观众端核心接口） */
    @PostMapping
    public Result<ReserveResultDTO> reserve(@RequestBody @Valid ReserveCommand cmd) {
        ReserveResultDTO result = reservationService.reserve(cmd);
        if (result.isSuccess()) {
            return Result.ok(result);
        }
        return Result.fail(400, result.getMessage());
    }

    /** 取消预约，回补库存 */
    @PostMapping("/cancel")
    public Result<ReserveResultDTO> cancel(@RequestParam Long slotId, @RequestParam int quantity) {
        return Result.ok(reservationService.cancel(slotId, quantity));
    }

    /** 确认预约（支付完成后） */
    @PostMapping("/confirm")
    public Result<Void> confirm(@RequestParam Long slotId, @RequestParam int quantity) {
        reservationService.confirm(slotId, quantity);
        return Result.ok();
    }
}
