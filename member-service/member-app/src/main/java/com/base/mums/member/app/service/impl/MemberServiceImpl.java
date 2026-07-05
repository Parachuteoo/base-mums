package com.base.mums.member.app.service.impl;

import com.base.mums.member.app.assembler.MemberAssembler;
import com.base.mums.member.app.dto.MemberDTO;
import com.base.mums.member.app.dto.PointRecordDTO;
import com.base.mums.member.app.service.MemberService;
import com.base.mums.member.domain.member.Member;
import com.base.mums.member.domain.member.MemberRepository;
import com.base.mums.member.domain.point.PointRecord;
import com.base.mums.member.domain.point.PointRecordRepository;
import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.common.core.result.ResultCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class MemberServiceImpl implements MemberService {

    private static final String LEVEL_BRONZE = "BRONZE";
    private static final String LEVEL_SILVER = "SILVER";
    private static final String LEVEL_GOLD = "GOLD";
    private static final String LEVEL_DIAMOND = "DIAMOND";

    private static final int THRESHOLD_SILVER = 1000;
    private static final int THRESHOLD_GOLD = 5000;
    private static final int THRESHOLD_DIAMOND = 20000;

    private final MemberRepository memberRepository;
    private final PointRecordRepository pointRecordRepository;
    private final MemberAssembler memberAssembler;

    @Override
    @Transactional(readOnly = true)
    public MemberDTO getByUserId(Long userId) {
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException(ResultCode.MEMBER_NOT_FOUND));
        return memberAssembler.toDTO(member);
    }

    @Override
    public void earnPoints(Long userId, int points, String type, String refId, String remark) {
        if (points <= 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "Points to earn must be positive");
        }

        Member member = getOrCreateMember(userId);
        member.earnPoints(points);
        memberRepository.updatePoints(userId, member.getTotalPoints(), member.getAvailablePoints());

        // Upgrade level after earning
        upgradeLevelIfNeeded(member);
        memberRepository.updateLevel(userId, member.getLevel());

        // Record point history
        PointRecord record = PointRecord.builder()
                .userId(userId)
                .memberId(member.getId())
                .points(points)
                .type(type)
                .refId(refId)
                .remark(remark)
                .createTime(LocalDateTime.now())
                .build();
        pointRecordRepository.save(record);

        log.info("Member {} earned {} points, total={}, available={}", userId, points, member.getTotalPoints(), member.getAvailablePoints());
    }

    @Override
    public void spendPoints(Long userId, int points, String type, String refId, String remark) {
        if (points <= 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "Points to spend must be positive");
        }

        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException(ResultCode.MEMBER_NOT_FOUND));

        if (!member.canSpend(points)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "Insufficient available points");
        }

        member.spendPoints(points);
        memberRepository.updatePoints(userId, member.getTotalPoints(), member.getAvailablePoints());

        PointRecord record = PointRecord.builder()
                .userId(userId)
                .memberId(member.getId())
                .points(-points)
                .type(type)
                .refId(refId)
                .remark(remark)
                .createTime(LocalDateTime.now())
                .build();
        pointRecordRepository.save(record);

        log.info("Member {} spent {} points, available remaining={}", userId, points, member.getAvailablePoints());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PointRecordDTO> getPointRecords(Long userId) {
        List<PointRecord> records = pointRecordRepository.findByUserId(userId);
        return records.stream().map(r -> PointRecordDTO.builder()
                .id(r.getId())
                .points(r.getPoints())
                .type(r.getType())
                .refId(r.getRefId())
                .remark(r.getRemark())
                .createTime(r.getCreateTime())
                .build()).collect(Collectors.toList());
    }

    @Override
    public MemberDTO buyMemberCard(Long userId, String cardType) {
        Member member = getOrCreateMember(userId);

        String cardNo = "MC" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();

        // Card valid for 365 days
        LocalDateTime expireAt = LocalDateTime.now().plusDays(365);

        member.setMemberCardNo(cardNo);
        member.setCardExpireAt(expireAt);
        memberRepository.save(member);

        log.info("Member {} bought card {} type={}, expires={}", userId, cardNo, cardType, expireAt);
        return memberAssembler.toDTO(member);
    }

    @Override
    public void checkCardExpiry() {
        // This would typically be called from a scheduled task.
        // For now it serves as an interface contract; actual batch processing
        // would query all members with expired cards and handle accordingly.
        log.debug("Card expiry check triggered");
    }

    // ---- private helpers ----

    private Member getOrCreateMember(Long userId) {
        return memberRepository.findByUserId(userId)
                .orElseGet(() -> {
                    log.info("Auto-creating member for userId={}", userId);
                    Member newMember = Member.builder()
                            .userId(userId)
                            .level(LEVEL_BRONZE)
                            .totalPoints(0)
                            .availablePoints(0)
                            .build();
                    return memberRepository.save(newMember);
                });
    }

    private void upgradeLevelIfNeeded(Member member) {
        int total = member.getTotalPoints();
        if (total >= THRESHOLD_DIAMOND && !LEVEL_DIAMOND.equals(member.getLevel())) {
            member.setLevel(LEVEL_DIAMOND);
            log.info("Member {} upgraded to DIAMOND", member.getUserId());
        } else if (total >= THRESHOLD_GOLD && !LEVEL_GOLD.equals(member.getLevel())) {
            member.setLevel(LEVEL_GOLD);
            log.info("Member {} upgraded to GOLD", member.getUserId());
        } else if (total >= THRESHOLD_SILVER && !LEVEL_SILVER.equals(member.getLevel())) {
            member.setLevel(LEVEL_SILVER);
            log.info("Member {} upgraded to SILVER", member.getUserId());
        }
    }
}
