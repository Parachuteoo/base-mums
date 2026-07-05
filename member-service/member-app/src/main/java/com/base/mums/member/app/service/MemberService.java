package com.base.mums.member.app.service;

import com.base.mums.member.app.dto.MemberDTO;
import com.base.mums.member.app.dto.PointRecordDTO;

import java.util.List;

public interface MemberService {

    MemberDTO getByUserId(Long userId);

    void earnPoints(Long userId, int points, String type, String refId, String remark);

    void spendPoints(Long userId, int points, String type, String refId, String remark);

    List<PointRecordDTO> getPointRecords(Long userId);

    MemberDTO buyMemberCard(Long userId, String cardType);

    void checkCardExpiry();
}
