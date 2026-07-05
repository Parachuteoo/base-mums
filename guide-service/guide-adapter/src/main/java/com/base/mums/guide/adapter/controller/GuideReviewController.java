package com.base.mums.guide.adapter.controller;

import com.base.mums.common.core.result.Result;
import com.base.mums.guide.app.dto.*;
import com.base.mums.guide.app.service.GuideReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/guide-review")
public class GuideReviewController {

    private final GuideReviewService reviewService;

    /** Create review */
    @PostMapping
    public Result<GuideReviewDTO> create(@RequestBody @Valid GuideReviewCreateCommand cmd,
                                          @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (userId != null) {
            cmd.setUserId(userId);
        }
        return Result.ok(reviewService.create(cmd));
    }

    /** Reviews by guide */
    @GetMapping("/guide/{guideId}")
    public Result<List<GuideReviewDTO>> byGuide(@PathVariable Long guideId) {
        return Result.ok(reviewService.findByGuideId(guideId));
    }
}
