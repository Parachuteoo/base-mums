package com.base.mums.member.app.service;

import com.base.mums.member.app.dto.*;

import java.util.List;

public interface MemberService {

    MemberDTO getByUserId(Long userId);
    MemberProfileDTO getProfile(Long userId);
    MemberProfileDTO join(Long userId);
    List<CardPlanDTO> getCardPlans();
    MemberProfileDTO activateCard(Long userId, String planCode);
    MemberAdminPageDTO adminPage(int pageNum, int pageSize, String keyword, String level, String cardStatus);
    MemberAdminDetailDTO adminDetail(Long memberId);
    MemberProfileDTO adjustPoints(Long memberId, int points, String reason);
    MemberProfileDTO updateDates(Long memberId, MemberDateUpdateCommand command, Long operatorId);
    MemberProfileDTO cancelCard(Long memberId, MemberCardCancelCommand command, Long operatorId);
    MemberProfileDTO rebindUser(Long memberId, MemberRebindCommand command, Long operatorId);
    void archive(Long memberId, MemberArchiveCommand command, Long operatorId);
    void deleteMembership(Long memberId, MemberDeleteCommand command, Long operatorId);

    void earnPoints(Long userId, int points, String type, String refId, String remark);

    void spendPoints(Long userId, int points, String type, String refId, String remark);
    void reversePoints(Long userId, int points, String refId, String remark);

    List<PointRecordDTO> getPointRecords(Long userId);

    MemberDTO buyMemberCard(Long userId, String cardType);

    void checkCardExpiry();
}
