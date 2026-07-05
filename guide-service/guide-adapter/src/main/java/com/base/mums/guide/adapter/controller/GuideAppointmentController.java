package com.base.mums.guide.adapter.controller;

import com.base.mums.common.core.result.Result;
import com.base.mums.guide.app.dto.*;
import com.base.mums.guide.app.service.GuideAppointmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/guide-appointment")
public class GuideAppointmentController {

    private final GuideAppointmentService appointmentService;

    /** Create appointment */
    @PostMapping
    public Result<GuideAppointmentDTO> create(@RequestBody GuideAppointmentCreateCommand cmd,
                                               @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (userId != null) {
            cmd.setUserId(userId);
        }
        return Result.ok(appointmentService.create(cmd));
    }

    /** My appointments */
    @GetMapping("/my")
    public Result<List<GuideAppointmentDTO>> my(@RequestHeader(value = "X-User-Id", required = false) Long userId) {
        return Result.ok(appointmentService.findByUserId(userId));
    }

    /** Appointments by guide */
    @GetMapping("/guide/{guideId}")
    public Result<List<GuideAppointmentDTO>> byGuide(@PathVariable Long guideId) {
        return Result.ok(appointmentService.findByGuideId(guideId));
    }

    /** Cancel appointment */
    @PutMapping("/{id}/cancel")
    public Result<GuideAppointmentDTO> cancel(@PathVariable Long id) {
        return Result.ok(appointmentService.cancel(id));
    }

    /** Complete appointment */
    @PutMapping("/{id}/complete")
    public Result<GuideAppointmentDTO> complete(@PathVariable Long id) {
        return Result.ok(appointmentService.complete(id));
    }
}
