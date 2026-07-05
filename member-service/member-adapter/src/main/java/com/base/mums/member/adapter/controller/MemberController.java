package com.base.mums.member.adapter.controller;

import com.base.mums.common.core.constant.GlobalConstants;
import com.base.mums.common.core.result.Result;
import com.base.mums.member.app.dto.*;
import com.base.mums.member.app.service.MemberService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/member")
@Slf4j
public class MemberController {

    private final MemberService memberService;

    @GetMapping("/me")
    public Result<MemberDTO> me(HttpServletRequest request) {
        String userIdHeader = request.getHeader(GlobalConstants.USER_ID_HEADER);
        Long userId = Long.valueOf(userIdHeader);
        return Result.ok(memberService.getByUserId(userId));
    }

    @PostMapping("/earn-points")
    public Result<MemberDTO> earnPoints(@RequestBody EarnPointsCommand cmd) {
        memberService.earnPoints(cmd.getUserId(), cmd.getPoints(), cmd.getType(), cmd.getRefId(), cmd.getRemark());
        return Result.ok(memberService.getByUserId(cmd.getUserId()));
    }

    @PostMapping("/spend-points")
    public Result<MemberDTO> spendPoints(@RequestBody SpendPointsCommand cmd) {
        memberService.spendPoints(cmd.getUserId(), cmd.getPoints(), cmd.getType(), cmd.getRefId(), cmd.getRemark());
        return Result.ok(memberService.getByUserId(cmd.getUserId()));
    }

    @PostMapping("/buy-card")
    public Result<MemberDTO> buyCard(@RequestParam Long userId, @RequestParam String cardType) {
        return Result.ok(memberService.buyMemberCard(userId, cardType));
    }

    @GetMapping("/records")
    public Result<List<PointRecordDTO>> records(HttpServletRequest request) {
        String userIdHeader = request.getHeader(GlobalConstants.USER_ID_HEADER);
        Long userId = Long.valueOf(userIdHeader);
        return Result.ok(memberService.getPointRecords(userId));
    }
}
