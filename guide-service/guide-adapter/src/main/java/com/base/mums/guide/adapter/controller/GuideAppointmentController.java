package com.base.mums.guide.adapter.controller;

import com.base.mums.common.core.constant.GlobalConstants;
import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.common.core.result.Result;
import com.base.mums.guide.app.dto.GuideAppointmentCreateCommand;
import com.base.mums.guide.app.dto.GuideAppointmentDTO;
import com.base.mums.guide.app.service.GuideAppointmentService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/guide-appointment")
public class GuideAppointmentController {
    private final GuideAppointmentService appointmentService;

    @PostMapping
    public Result<GuideAppointmentDTO> create(@RequestBody GuideAppointmentCreateCommand cmd,
                                               HttpServletRequest request) {
        cmd.setUserId(currentUserId(request));
        return Result.ok(appointmentService.create(cmd));
    }

    @GetMapping("/my")
    public Result<List<GuideAppointmentDTO>> my(HttpServletRequest request) {
        return Result.ok(appointmentService.findByUserId(currentUserId(request)));
    }

    @GetMapping("/guide/{guideId}")
    public Result<List<GuideAppointmentDTO>> byGuide(@PathVariable Long guideId) {
        return Result.ok(appointmentService.findByGuideId(guideId));
    }

    @PutMapping("/{id}/cancel")
    public Result<GuideAppointmentDTO> cancel(@PathVariable Long id, HttpServletRequest request) {
        authorize(id, request);
        return Result.ok(appointmentService.cancel(id));
    }

    @PutMapping("/{id}/complete")
    public Result<GuideAppointmentDTO> complete(@PathVariable Long id, HttpServletRequest request) {
        requireAdmin(request);
        return Result.ok(appointmentService.complete(id));
    }

    private void authorize(Long id, HttpServletRequest request) {
        GuideAppointmentDTO appointment = appointmentService.findById(id);
        if (!isAdmin(request) && !currentUserId(request).equals(appointment.getUserId())) {
            throw new BusinessException(403, "无权操作该预约");
        }
    }

    private Long currentUserId(HttpServletRequest request) {
        String value = request.getHeader(GlobalConstants.USER_ID_HEADER);
        if (value == null || value.isBlank()) throw new BusinessException(401, "请先登录");
        return Long.valueOf(value);
    }

    private boolean isAdmin(HttpServletRequest request) {
        String roles = request.getHeader(GlobalConstants.USER_ROLES_HEADER);
        return roles != null && Arrays.stream(roles.split(","))
                .anyMatch(GlobalConstants::isBackofficeRole);
    }

    private void requireAdmin(HttpServletRequest request) {
        if (!isAdmin(request)) throw new BusinessException(403, "仅管理员可以完成预约");
    }
}
