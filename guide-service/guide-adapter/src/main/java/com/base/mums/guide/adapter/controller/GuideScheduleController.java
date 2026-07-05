package com.base.mums.guide.adapter.controller;

import com.base.mums.common.core.result.Result;
import com.base.mums.guide.app.dto.*;
import com.base.mums.guide.app.service.GuideScheduleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/guide-schedule")
public class GuideScheduleController {

    private final GuideScheduleService scheduleService;

    /** Query schedules by guide */
    @GetMapping("/guide/{guideId}")
    public Result<List<GuideScheduleDTO>> findByGuide(@PathVariable Long guideId) {
        return Result.ok(scheduleService.findByGuideId(guideId));
    }

    /** Create schedule */
    @PostMapping
    public Result<GuideScheduleDTO> create(@RequestBody GuideScheduleCreateCommand cmd) {
        return Result.ok(scheduleService.create(cmd));
    }

    /** Delete schedule */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        scheduleService.delete(id);
        return Result.ok();
    }
}
