package com.base.mums.member.adapter.controller;

import com.base.mums.common.core.constant.GlobalConstants;
import com.base.mums.common.core.result.Result;
import com.base.mums.common.security.annotation.RequiresPermission;
import com.base.mums.member.app.dto.*;
import com.base.mums.member.app.service.MemberService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/member")
public class MemberController {
    private final MemberService service;

    private Long uid(HttpServletRequest request) {
        return Long.valueOf(request.getHeader(GlobalConstants.USER_ID_HEADER));
    }

    @GetMapping("/profile")
    public Result<MemberProfileDTO> profile(HttpServletRequest request) {
        return Result.ok(service.getProfile(uid(request)));
    }

    @PostMapping("/join")
    public Result<MemberProfileDTO> join(HttpServletRequest request) {
        return Result.ok(service.join(uid(request)));
    }

    @GetMapping("/card-plans")
    public Result<List<CardPlanDTO>> plans() {
        return Result.ok(service.getCardPlans());
    }

    @PostMapping("/card/activate")
    public Result<MemberProfileDTO> activate(@RequestBody ActivateCardCommand command, HttpServletRequest request) {
        return Result.ok(service.activateCard(uid(request), command.getPlanCode()));
    }

    @GetMapping("/me")
    public Result<MemberDTO> me(HttpServletRequest request) {
        return Result.ok(service.getByUserId(uid(request)));
    }

    @GetMapping("/records")
    public Result<List<PointRecordDTO>> records(HttpServletRequest request) {
        return Result.ok(service.getPointRecords(uid(request)));
    }

    @PostMapping("/earn-points")
    public Result<MemberDTO> earn(@RequestBody EarnPointsCommand command) {
        service.earnPoints(command.getUserId(), command.getPoints(), command.getType(), command.getRefId(), command.getRemark());
        return Result.ok(service.getByUserId(command.getUserId()));
    }

    @PostMapping("/spend-points")
    public Result<MemberDTO> spend(@RequestBody SpendPointsCommand command) {
        service.spendPoints(command.getUserId(), command.getPoints(), command.getType(), command.getRefId(), command.getRemark());
        return Result.ok(service.getByUserId(command.getUserId()));
    }

    @PostMapping("/reverse-points")
    public Result<Void> reverse(@RequestBody EarnPointsCommand command) {
        service.reversePoints(command.getUserId(), command.getPoints(), command.getRefId(), command.getRemark());
        return Result.ok();
    }

    @PostMapping("/buy-card")
    public Result<MemberDTO> buy(@RequestParam Long userId, @RequestParam String cardType) {
        return Result.ok(service.buyMemberCard(userId, cardType));
    }

    @GetMapping("/admin/page")
    @RequiresPermission("member:list")
    public Result<MemberAdminPageDTO> page(@RequestParam(defaultValue = "1") int pageNum,
                                           @RequestParam(defaultValue = "20") int pageSize,
                                           @RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) String level,
                                           @RequestParam(required = false) String cardStatus) {
        return Result.ok(service.adminPage(pageNum, pageSize, keyword, level, cardStatus));
    }

    @GetMapping("/admin/{id}")
    @RequiresPermission("member:list")
    public Result<MemberAdminDetailDTO> detail(@PathVariable Long id) {
        return Result.ok(service.adminDetail(id));
    }

    @PostMapping("/admin/{id}/adjust-points")
    @RequiresPermission("member:manage")
    public Result<MemberProfileDTO> adjust(@PathVariable Long id, @RequestBody AdjustPointsCommand command) {
        return Result.ok(service.adjustPoints(id, command.getPoints(), command.getReason()));
    }

    @PostMapping("/admin/{id}/card/activate-or-renew")
    @RequiresPermission("member:manage")
    public Result<MemberProfileDTO> renew(@PathVariable Long id, @RequestBody ActivateCardCommand command) {
        return Result.ok(service.activateCard(service.adminDetail(id).getProfile().getUserId(), command.getPlanCode()));
    }

    @PutMapping("/admin/{id}/dates")
    @RequiresPermission("member:manage")
    public Result<MemberProfileDTO> updateDates(@PathVariable Long id,
                                                @Valid @RequestBody MemberDateUpdateCommand command,
                                                HttpServletRequest request) {
        return Result.ok(service.updateDates(id, command, uid(request)));
    }

    @PostMapping("/admin/{id}/card/cancel")
    @RequiresPermission("member:manage")
    public Result<MemberProfileDTO> cancelCard(@PathVariable Long id,
                                               @Valid @RequestBody MemberCardCancelCommand command,
                                               HttpServletRequest request) {
        return Result.ok(service.cancelCard(id, command, uid(request)));
    }

    @PostMapping("/admin/{id}/rebind")
    @RequiresPermission("member:manage")
    public Result<MemberProfileDTO> rebind(@PathVariable Long id,
                                           @Valid @RequestBody MemberRebindCommand command,
                                           HttpServletRequest request) {
        return Result.ok(service.rebindUser(id, command, uid(request)));
    }

    @PostMapping("/admin/{id}/archive")
    @RequiresPermission("member:manage")
    public Result<Void> archive(@PathVariable Long id,
                                @Valid @RequestBody MemberArchiveCommand command,
                                HttpServletRequest request) {
        service.archive(id, command, uid(request));
        return Result.ok();
    }

    @DeleteMapping("/admin/{id}")
    @RequiresPermission("member:manage")
    public Result<Void> deleteMembership(@PathVariable Long id,
                                         @Valid @RequestBody MemberDeleteCommand command,
                                         HttpServletRequest request) {
        service.deleteMembership(id, command, uid(request));
        return Result.ok();
    }
}
