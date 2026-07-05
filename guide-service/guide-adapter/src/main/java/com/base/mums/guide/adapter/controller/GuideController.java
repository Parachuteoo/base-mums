package com.base.mums.guide.adapter.controller;

import com.base.mums.common.core.result.Result;
import com.base.mums.common.security.annotation.RequiresPermission;
import com.base.mums.guide.app.dto.*;
import com.base.mums.guide.app.service.GuideService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/guide")
public class GuideController {

    private final GuideService guideService;

    /** Page query */
    @GetMapping
    public Result<PageResult<GuideDTO>> page(GuidePageQuery query) {
        return Result.ok(guideService.findPage(query));
    }

    /** Detail */
    @GetMapping("/{id}")
    public Result<GuideDTO> detail(@PathVariable Long id) {
        return Result.ok(guideService.findById(id));
    }

    /** Create */
    @PostMapping
    @RequiresPermission("guide:add")
    public Result<GuideDTO> create(@RequestBody @Valid GuideCreateCommand cmd) {
        return Result.ok(guideService.create(cmd));
    }

    /** Update */
    @PutMapping("/{id}")
    public Result<GuideDTO> update(@PathVariable Long id, @RequestBody GuideUpdateCommand cmd) {
        cmd.setId(id);
        return Result.ok(guideService.update(cmd));
    }

    /** Delete */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        guideService.delete(id);
        return Result.ok();
    }

    /** Toggle status */
    @PutMapping("/{id}/status")
    public Result<GuideDTO> toggleStatus(@PathVariable Long id, @RequestParam Integer status) {
        return Result.ok(guideService.updateStatus(id, status));
    }
}
