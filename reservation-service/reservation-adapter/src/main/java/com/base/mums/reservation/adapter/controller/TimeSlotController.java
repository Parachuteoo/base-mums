package com.base.mums.reservation.adapter.controller;

import com.base.mums.common.core.result.Result;
import com.base.mums.common.security.annotation.RequiresPermission;
import com.base.mums.reservation.app.dto.TimeSlotCreateCommand;
import com.base.mums.reservation.app.dto.TimeSlotDTO;
import com.base.mums.reservation.app.service.TimeSlotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/timeslot")
public class TimeSlotController {

    private final TimeSlotService timeSlotService;

    /** 查询某展览的全部时段 */
    @GetMapping("/exhibition/{exhibitionId}")
    public Result<List<TimeSlotDTO>> findByExhibition(@PathVariable Long exhibitionId) {
        return Result.ok(timeSlotService.findByExhibition(exhibitionId));
    }

    /** 查询某展览某日期的可用时段（观众端） */
    @GetMapping("/available")
    public Result<List<TimeSlotDTO>> available(
            @RequestParam Long exhibitionId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.ok(timeSlotService.findByExhibitionAndDate(exhibitionId, date));
    }

    /** 查询剩余容量 */
    @GetMapping("/{id}/capacity")
    public Result<Integer> capacity(@PathVariable Long id) {
        return Result.ok(timeSlotService.getRemainingCapacity(id));
    }

    /** 服务间调用：按 ID 查询完整时段，用于入馆时间校验。 */
    @GetMapping("/internal/{id}")
    public TimeSlotDTO internalDetail(@PathVariable Long id) {
        return timeSlotService.findById(id);
    }

    /** 创建时段 */
    @PostMapping
    @RequiresPermission("timeslot:add")
    public Result<TimeSlotDTO> create(@RequestBody @Valid TimeSlotCreateCommand cmd) {
        return Result.ok(timeSlotService.create(cmd));
    }

    /** 批量创建时段 */
    @PostMapping("/batch")
    @RequiresPermission("timeslot:add")
    public Result<List<TimeSlotDTO>> batchCreate(@RequestBody @Valid List<TimeSlotCreateCommand> commands) {
        return Result.ok(timeSlotService.batchCreate(commands));
    }

    /** 删除时段 */
    @DeleteMapping("/{id}")
    @RequiresPermission("timeslot:delete")
    public Result<Void> delete(@PathVariable Long id) {
        timeSlotService.delete(id);
        return Result.ok();
    }
}
