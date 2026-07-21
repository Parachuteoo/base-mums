package com.base.mums.member.app.service.impl;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.common.core.result.ResultCode;
import com.base.mums.member.app.assembler.MemberAssembler;
import com.base.mums.member.app.dto.CardPlanDTO;
import com.base.mums.member.app.dto.MemberAdminDetailDTO;
import com.base.mums.member.app.dto.MemberAdminPageDTO;
import com.base.mums.member.app.dto.MemberDTO;
import com.base.mums.member.app.dto.MemberProfileDTO;
import com.base.mums.member.app.dto.MemberArchiveCommand;
import com.base.mums.member.app.dto.MemberCardCancelCommand;
import com.base.mums.member.app.dto.MemberDateUpdateCommand;
import com.base.mums.member.app.dto.MemberDeleteCommand;
import com.base.mums.member.app.dto.MemberMaintenanceRecordDTO;
import com.base.mums.member.app.dto.MemberRebindCommand;
import com.base.mums.member.app.dto.PointRecordDTO;
import com.base.mums.member.app.service.MemberService;
import com.base.mums.member.domain.card.CardType;
import com.base.mums.member.domain.card.MemberCardEntitlement;
import com.base.mums.member.domain.card.MemberCardEntitlementRepository;
import com.base.mums.member.domain.card.MemberCardPortfolio;
import com.base.mums.member.domain.gateway.UserIdentity;
import com.base.mums.member.domain.gateway.UserIdentityGateway;
import com.base.mums.member.domain.coupon.CouponFlashSaleRecordRepository;
import com.base.mums.member.domain.coupon.UserCouponRepository;
import com.base.mums.member.domain.maintenance.MemberMaintenanceRecord;
import com.base.mums.member.domain.maintenance.MemberMaintenanceRecordRepository;
import com.base.mums.member.domain.member.Member;
import com.base.mums.member.domain.member.MemberRepository;
import com.base.mums.member.domain.point.PointRecord;
import com.base.mums.member.domain.point.PointRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class MemberServiceImpl implements MemberService {
    private static final Map<String, Integer> LIMITS = new LinkedHashMap<>();
    private static final Map<String, String> NAMES = Map.of(
            "BRONZE", "青铜", "SILVER", "白银", "GOLD", "黄金", "DIAMOND", "钻石");
    private static final List<CardPlanDTO> PLANS = List.of(
            CardPlanDTO.builder().planCode(CardType.STANDARD_ANNUAL.name()).planName("澜友年卡")
                    .price(new BigDecimal("199.00")).validDays(365).priority(CardType.STANDARD_ANNUAL.priority())
                    .description("全年会员身份与常设展优先预约").build(),
            CardPlanDTO.builder().planCode(CardType.PREMIUM_ANNUAL.name()).planName("澜友尊享年卡")
                    .price(new BigDecimal("399.00")).validDays(365).priority(CardType.PREMIUM_ANNUAL.priority())
                    .description("高阶权益：会员专场、主题导览与最高预约优先级").build());

    static {
        LIMITS.put("BRONZE", 0);
        LIMITS.put("SILVER", 1000);
        LIMITS.put("GOLD", 5000);
        LIMITS.put("DIAMOND", 20000);
    }

    private final MemberRepository memberRepository;
    private final MemberCardEntitlementRepository cardRepository;
    private final PointRecordRepository pointRecordRepository;
    private final UserCouponRepository userCouponRepository;
    private final CouponFlashSaleRecordRepository flashSaleRecordRepository;
    private final MemberMaintenanceRecordRepository maintenanceRecordRepository;
    private final MemberAssembler memberAssembler;
    private final UserIdentityGateway userIdentityGateway;

    @Override
    @Transactional(readOnly = true)
    public MemberDTO getByUserId(Long uid) {
        Member member = byUser(uid);
        projectCurrentCard(member, portfolio(member, false), LocalDateTime.now());
        return memberAssembler.toDTO(member);
    }

    @Override
    @Transactional(readOnly = true)
    public MemberProfileDTO getProfile(Long uid) {
        return memberRepository.findByUserId(uid)
                .map(member -> profile(member, portfolio(member, false)))
                .orElseGet(() -> empty(uid));
    }

    @Override
    public MemberProfileDTO join(Long uid) {
        Member member = memberRepository.findByUserId(uid).orElseGet(() -> memberRepository.save(Member.builder()
                .userId(uid).level("BRONZE").joinTime(LocalDateTime.now()).cardStatus("NONE").build()));
        return profile(member, portfolio(member, false));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CardPlanDTO> getCardPlans() {
        return PLANS;
    }

    @Override
    public MemberProfileDTO activateCard(Long uid, String code) {
        Member member = byUser(uid);
        CardPlanDTO plan = plan(code);
        CardType type = CardType.fromCode(code);
        LocalDateTime now = LocalDateTime.now();
        MemberCardPortfolio cards = portfolio(member, true);

        if (member.getMemberCardNo() == null || member.getMemberCardNo().isBlank()) {
            member.setMemberCardNo("GL" + uid + String.format("%04d", ThreadLocalRandom.current().nextInt(10_000)));
        }
        cards.activate(type, plan.getValidDays(), now);
        Long memberId = member.getId();
        cards.all().forEach(card -> card.setMemberId(memberId));
        cardRepository.saveAll(cards.all());

        projectCurrentCard(member, cards, now);
        member = memberRepository.save(member);
        record(member, 0, "CARD_ACTIVATE", code, plan.getPlanName() + "开通/续期");
        return profile(member, cards);
    }

    @Override
    @Transactional(readOnly = true)
    public MemberAdminPageDTO adminPage(int pageNum, int pageSize, String keyword, String level, String status) {
        int pn = Math.max(1, pageNum);
        int ps = Math.min(100, Math.max(1, pageSize));
        List<Member> members = memberRepository.findAll();
        Map<Long, UserIdentity> identities = userIdentityGateway.findByIds(
                members.stream().map(Member::getUserId).toList());
        String normalizedKeyword = blank(keyword) ? null : keyword.trim().toLowerCase();
        List<MemberProfileDTO> all = members.stream()
                .map(member -> enrichIdentity(profile(member, portfolio(member, false)), identities.get(member.getUserId())))
                .filter(item -> normalizedKeyword == null || matchesKeyword(item, normalizedKeyword))
                .filter(item -> blank(level) || level.equals(item.getLevel()))
                .filter(item -> blank(status) || status.equals(item.getCard().getCardStatus()))
                .collect(Collectors.toList());
        int from = Math.min(all.size(), (pn - 1) * ps);
        int to = Math.min(all.size(), from + ps);
        long activeCardCount = all.stream().filter(item -> "ACTIVE".equals(item.getCard().getCardStatus())).count();
        long availablePointsTotal = all.stream().mapToLong(MemberProfileDTO::getAvailablePoints).sum();
        long orphanAccountCount = all.stream().filter(item -> Integer.valueOf(-1).equals(item.getAccountStatus())).count();
        return MemberAdminPageDTO.builder()
                .total(all.size()).pageNum(pn).pageSize(ps)
                .activeCardCount(activeCardCount).availablePointsTotal(availablePointsTotal)
                .orphanAccountCount(orphanAccountCount)
                .records(all.subList(from, to)).build();
    }

    @Override
    @Transactional(readOnly = true)
    public MemberAdminDetailDTO adminDetail(Long id) {
        Member member = byId(id);
        UserIdentity identity = userIdentityGateway.findByIds(List.of(member.getUserId())).get(member.getUserId());
        return MemberAdminDetailDTO.builder()
                .profile(enrichIdentity(profile(member, portfolio(member, false)), identity))
                .pointRecords(dtos(pointRecordRepository.findByMemberId(id)))
                .maintenanceRecords(maintenanceDtos(maintenanceRecordRepository.findByMemberId(id)))
                .build();
    }

    @Override
    public MemberProfileDTO updateDates(Long id, MemberDateUpdateCommand command, Long operatorId) {
        Member member = byId(id);
        LocalDateTime now = LocalDateTime.now();
        if (command.getJoinTime().isAfter(now)) throw bad("入会时间不能晚于当前时间");

        List<MemberCardEntitlement> cards = new ArrayList<>(portfolio(member, true).all());
        Map<CardType, MemberCardEntitlement> existing = cards.stream()
                .collect(Collectors.toMap(MemberCardEntitlement::getCardType, card -> card));
        String before = maintenanceSnapshot(member, cards);
        for (MemberDateUpdateCommand.CardDateItem item : Optional.ofNullable(command.getCards()).orElse(List.of())) {
            CardType cardType = CardType.fromCode(item.getCardType());
            MemberCardEntitlement card = existing.get(cardType);
            if (card == null) throw bad("不能维护尚未开通的年卡：" + item.getCardType());
            if (!item.getStartAt().isBefore(item.getExpireAt())) throw bad("年卡到期时间必须晚于开始时间");
            card.setServiceStartAt(item.getStartAt());
            card.setExpireAt(item.getExpireAt());
        }
        validateNoCardOverlap(cards);
        member.setJoinTime(command.getJoinTime());
        cardRepository.saveAll(cards);
        projectCurrentCard(member, new MemberCardPortfolio(cards), now);
        member = memberRepository.save(member);
        writeMaintenance(id, operatorId, "UPDATE_DATES", command.getReason(), before,
                maintenanceSnapshot(member, cards));
        return enrichIdentity(profile(member, new MemberCardPortfolio(cards)),
                userIdentityGateway.findByIds(List.of(member.getUserId())).get(member.getUserId()));
    }

    @Override
    public MemberProfileDTO cancelCard(Long id, MemberCardCancelCommand command, Long operatorId) {
        Member member = byId(id);
        List<MemberCardEntitlement> cards = new ArrayList<>(portfolio(member, true).all());
        LocalDateTime now = LocalDateTime.now();
        String scope = command.getCardType().trim().toUpperCase();
        CardType selectedType = null;
        if (!"ALL".equals(scope)) {
            try {
                selectedType = CardType.fromCode(scope);
            } catch (IllegalArgumentException exception) {
                throw bad("未知年卡类型");
            }
        }
        CardType targetType = selectedType;
        List<MemberCardEntitlement> targets = "ALL".equals(scope)
                ? cards.stream().filter(card -> card.getExpireAt() != null && card.getExpireAt().isAfter(now)).toList()
                : cards.stream().filter(card -> card.getCardType() == targetType
                        && card.getExpireAt() != null && card.getExpireAt().isAfter(now)).toList();
        if (targets.isEmpty()) throw bad("所选范围没有可取消的未到期年卡");

        String before = maintenanceSnapshot(member, cards);
        targets.forEach(card -> card.terminateAt(now));
        cardRepository.saveAll(cards);
        MemberCardPortfolio portfolio = new MemberCardPortfolio(cards);
        projectCurrentCard(member, portfolio, now);
        member = memberRepository.save(member);
        String action = "ALL".equals(scope) ? "CANCEL_MEMBERSHIP" : "CANCEL_CARD";
        writeMaintenance(id, operatorId, action, command.getReason(), before,
                maintenanceSnapshot(member, cards));
        return enrichIdentity(profile(member, portfolio),
                userIdentityGateway.findByIds(List.of(member.getUserId())).get(member.getUserId()));
    }

    @Override
    public MemberProfileDTO rebindUser(Long id, MemberRebindCommand command, Long operatorId) {
        Member member = byId(id);
        Long sourceUserId = member.getUserId();
        if (userIdentityGateway.findByIds(List.of(sourceUserId)).get(sourceUserId) != null) {
            throw bad("仅认证账号已不存在的异常会员允许重新绑定");
        }
        Long targetUserId = command.getTargetUserId();
        if (sourceUserId.equals(targetUserId)) throw bad("目标用户不能与原用户相同");
        UserIdentity target = userIdentityGateway.findByIds(List.of(targetUserId)).get(targetUserId);
        if (target == null || !Integer.valueOf(1).equals(target.getStatus())) throw bad("目标用户不存在或未启用");
        if (memberRepository.findByUserId(targetUserId).isPresent()) throw bad("目标用户已经拥有会员档案");

        String before = "原用户ID=" + sourceUserId;
        pointRecordRepository.rebindUser(id, targetUserId);
        userCouponRepository.rebindUser(sourceUserId, targetUserId);
        flashSaleRecordRepository.rebindUser(sourceUserId, targetUserId);
        member.setUserId(targetUserId);
        member = memberRepository.save(member);
        writeMaintenance(id, operatorId, "REBIND_USER", command.getReason(), before,
                "新用户ID=" + targetUserId + "，账号=" + target.getUsername());
        return enrichIdentity(profile(member, portfolio(member, false)), target);
    }

    @Override
    public void archive(Long id, MemberArchiveCommand command, Long operatorId) {
        Member member = byId(id);
        Long userId = member.getUserId();
        if (userIdentityGateway.findByIds(List.of(userId)).get(userId) != null) {
            throw bad("正常账号不能归档会员档案，请在用户管理中处理账号状态");
        }
        if (member.getAvailablePoints() > 0) throw bad("该档案仍有可用积分，请先重新绑定账号");
        List<MemberCardEntitlement> cards = cardRepository.findByMemberId(id);
        if (cards.stream().anyMatch(card -> card.getExpireAt() != null && card.getExpireAt().isAfter(LocalDateTime.now()))) {
            throw bad("该档案仍有未到期年卡，请先重新绑定账号");
        }
        String before = maintenanceSnapshot(member, cards);
        writeMaintenance(id, operatorId, "ARCHIVE", command.getReason(), before, "已逻辑归档");
        if (memberRepository.archiveById(id) != 1) throw bad("会员档案归档失败，请刷新后重试");
    }

    @Override
    public void deleteMembership(Long id, MemberDeleteCommand command, Long operatorId) {
        Member member = byId(id);
        if (!String.valueOf(member.getId()).equals(command.getConfirmation().trim())) {
            throw bad("会员编号确认不匹配");
        }
        List<MemberCardEntitlement> cards = new ArrayList<>(portfolio(member, true).all());
        String before = maintenanceSnapshot(member, cards);
        LocalDateTime now = LocalDateTime.now();
        cards.stream().filter(card -> card.getExpireAt() != null && card.getExpireAt().isAfter(now))
                .forEach(card -> card.terminateAt(now));
        if (!cards.isEmpty()) cardRepository.saveAll(cards);

        int clearedPoints = member.getAvailablePoints();
        if (clearedPoints > 0) {
            member.spendPoints(clearedPoints);
            sync(member);
            record(member, -clearedPoints, "MEMBER_DELETE", String.valueOf(id), "注销会员时清退剩余积分：" + command.getReason());
        }
        projectCurrentCard(member, new MemberCardPortfolio(cards), now);
        memberRepository.save(member);
        writeMaintenance(id, operatorId, "DELETE_MEMBERSHIP", command.getReason(), before,
                "会员档案已逻辑删除，未到期年卡已终止，可用积分已清零；登录账号及历史业务数据保留");
        if (memberRepository.archiveById(id) != 1) throw bad("会员档案删除失败，请刷新后重试");
    }

    @Override
    public MemberProfileDTO adjustPoints(Long id, int points, String reason) {
        if (points == 0 || blank(reason)) throw bad("积分变动值和原因不能为空");
        Member member = byId(id);
        if (points > 0) member.earnPoints(points);
        else member.spendPoints(-points);
        sync(member);
        record(member, points, "ADMIN_ADJUST", String.valueOf(id), reason);
        return profile(member, portfolio(member, false));
    }

    @Override
    public void earnPoints(Long uid, int points, String type, String ref, String remark) {
        if (points <= 0) throw bad("增加积分必须大于0");
        Optional<Member> optional = memberRepository.findByUserId(uid);
        if (optional.isEmpty()) {
            log.info("User {} has not joined; points skipped", uid);
            return;
        }
        Member member = optional.get();
        member.earnPoints(points);
        sync(member);
        record(member, points, blank(type) ? "PURCHASE" : type, ref, remark);
    }

    @Override
    public void spendPoints(Long uid, int points, String type, String ref, String remark) {
        Member member = byUser(uid);
        if (points <= 0 || !member.canSpend(points)) throw bad("可用积分不足");
        member.spendPoints(points);
        memberRepository.updatePoints(uid, member.getTotalPoints(), member.getAvailablePoints());
        record(member, -points, blank(type) ? "EXCHANGE" : type, ref, remark);
    }

    @Override
    public void reversePoints(Long uid, int points, String ref, String remark) {
        memberRepository.findByUserId(uid).ifPresent(member -> {
            member.reversePoints(points);
            sync(member);
            record(member, -points, "PURCHASE_REFUND", ref, remark);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public List<PointRecordDTO> getPointRecords(Long uid) {
        return dtos(pointRecordRepository.findByUserId(uid));
    }

    @Override
    public MemberDTO buyMemberCard(Long uid, String type) {
        activateCard(uid, ("GOLD".equals(type) || "PLATINUM".equals(type) || CardType.PREMIUM_ANNUAL.name().equals(type))
                ? CardType.PREMIUM_ANNUAL.name() : CardType.STANDARD_ANNUAL.name());
        return getByUserId(uid);
    }

    @Override
    public void checkCardExpiry() {
        LocalDateTime now = LocalDateTime.now();
        memberRepository.findAll().forEach(member -> {
            projectCurrentCard(member, portfolio(member, false), now);
            memberRepository.save(member);
        });
    }

    private MemberCardPortfolio portfolio(Member member, boolean persistLegacy) {
        List<MemberCardEntitlement> existing = cardRepository.findByMemberId(member.getId());
        if (existing.isEmpty() && member.getCardType() != null && member.getCardExpireAt() != null) {
            MemberCardEntitlement legacy = MemberCardEntitlement.builder()
                    .memberId(member.getId())
                    .cardType(CardType.fromCode(member.getCardType()))
                    .serviceStartAt(member.getCardStartAt() != null ? member.getCardStartAt() : LocalDateTime.now())
                    .expireAt(member.getCardExpireAt())
                    .build();
            existing = List.of(legacy);
            if (persistLegacy) existing = cardRepository.saveAll(existing);
        }
        return new MemberCardPortfolio(existing);
    }

    private void projectCurrentCard(Member member, MemberCardPortfolio cards, LocalDateTime now) {
        Optional<MemberCardEntitlement> current = cards.activeAt(now);
        MemberCardEntitlement projected = current.orElseGet(() -> cards.all().stream().findFirst().orElse(null));
        if (projected == null) {
            member.setCardType(null);
            member.setCardStatus("NONE");
            member.setCardStartAt(null);
            member.setCardExpireAt(null);
            return;
        }
        member.setCardType(projected.getCardType().name());
        member.setCardStatus(cards.statusOf(projected, now));
        member.setCardStartAt(projected.getServiceStartAt());
        member.setCardExpireAt(projected.getExpireAt());
    }

    private MemberProfileDTO profile(Member member, MemberCardPortfolio cards) {
        LocalDateTime now = LocalDateTime.now();
        Optional<MemberCardEntitlement> active = cards.activeAt(now);
        List<MemberProfileDTO.CardDTO> cardDtos = cards.all().stream()
                .map(card -> cardDto(member, cards, card, active, now))
                .toList();
        MemberProfileDTO.CardDTO current = active
                .map(card -> cardDto(member, cards, card, active, now))
                .orElseGet(() -> cardDtos.stream().findFirst().orElseGet(() -> MemberProfileDTO.CardDTO.builder()
                        .cardNo(member.getMemberCardNo()).cardStatus("NONE").statusNote("未开通年卡").build()));

        String next = switch (member.getLevel()) {
            case "BRONZE" -> "SILVER";
            case "SILVER" -> "GOLD";
            case "GOLD" -> "DIAMOND";
            default -> null;
        };
        int low = LIMITS.getOrDefault(member.getLevel(), 0);
        int high = next == null ? low : LIMITS.get(next);
        int progress = next == null ? 100 : Math.min(100, Math.max(0,
                (member.getTotalPoints() - low) * 100 / Math.max(1, high - low)));
        CardType activeType = active.map(MemberCardEntitlement::getCardType).orElse(null);

        return MemberProfileDTO.builder()
                .joined(true).memberId(member.getId()).userId(member.getUserId())
                .level(member.getLevel()).levelName(NAMES.getOrDefault(member.getLevel(), member.getLevel()))
                .totalPoints(member.getTotalPoints()).availablePoints(member.getAvailablePoints())
                .joinTime(member.getJoinTime() != null ? member.getJoinTime() : member.getCreateTime())
                .nextLevel(next).nextLevelThreshold(next == null ? member.getTotalPoints() : high)
                .pointsToNextLevel(next == null ? 0 : Math.max(0, high - member.getTotalPoints()))
                .levelProgress(progress).benefits(benefits(member.getLevel(), activeType))
                .card(current).cards(cardDtos).build();
    }

    private MemberProfileDTO enrichIdentity(MemberProfileDTO profile, UserIdentity identity) {
        if (identity == null) {
            profile.setAccountStatus(-1);
            return profile;
        }
        profile.setUsername(identity.getUsername());
        profile.setNickname(identity.getNickname());
        profile.setAvatar(identity.getAvatar());
        profile.setEmail(identity.getEmail());
        profile.setPhone(identity.getPhone());
        profile.setAccountStatus(identity.getStatus());
        return profile;
    }

    private boolean matchesKeyword(MemberProfileDTO item, String keyword) {
        return contains(item.getNickname(), keyword)
                || contains(item.getUsername(), keyword)
                || contains(item.getPhone(), keyword)
                || String.valueOf(item.getUserId()).contains(keyword)
                || String.valueOf(item.getMemberId()).contains(keyword)
                || contains(item.getCard().getCardNo(), keyword);
    }

    private boolean contains(String value, String keyword) {
        return value != null && value.toLowerCase().contains(keyword);
    }

    private MemberProfileDTO.CardDTO cardDto(Member member, MemberCardPortfolio cards,
                                             MemberCardEntitlement card,
                                             Optional<MemberCardEntitlement> active,
                                             LocalDateTime now) {
        String status = cards.statusOf(card, now);
        return MemberProfileDTO.CardDTO.builder()
                .cardNo(member.getMemberCardNo())
                .cardType(card.getCardType().name())
                .cardName(plan(card.getCardType().name()).getPlanName())
                .cardStatus(status)
                .cardStartAt(card.getServiceStartAt())
                .cardExpireAt(card.getExpireAt())
                .daysRemaining(card.remainingDaysAt(now))
                .priority(card.getCardType().priority())
                .current(active.map(value -> value.getCardType() == card.getCardType()).orElse(false))
                .statusNote(switch (status) {
                    case "ACTIVE" -> "当前生效";
                    case "PAUSED" -> "尊享年卡生效期间暂停计时";
                    case "QUEUED" -> "待高优先级年卡到期后生效";
                    default -> "已到期";
                })
                .build();
    }

    private MemberProfileDTO empty(Long uid) {
        return MemberProfileDTO.builder().joined(false).userId(uid).benefits(List.of()).cards(List.of())
                .card(MemberProfileDTO.CardDTO.builder().cardStatus("NONE").statusNote("未开通年卡").build())
                .build();
    }

    private List<MemberProfileDTO.BenefitDTO> benefits(String level, CardType activeCard) {
        List<MemberProfileDTO.BenefitDTO> benefits = new ArrayList<>();
        benefits.add(benefit("POINTS", "观展积分", "购票后按实付金额累计成长积分"));
        benefits.add(benefit("PRIORITY", "优先预约", "优先获知热门展览与活动"));
        if (!"BRONZE".equals(level)) benefits.add(benefit("EVENT", "会员专场", "参与会员主题导览与文化活动"));
        if (List.of("GOLD", "DIAMOND").contains(level)) benefits.add(benefit("GUIDE", "专属讲解", "优先预约精选讲解场次"));
        if (activeCard == CardType.STANDARD_ANNUAL) {
            benefits.add(benefit("ANNUAL", "年卡权益", "全年常设展优先预约"));
        } else if (activeCard == CardType.PREMIUM_ANNUAL) {
            benefits.add(benefit("PREMIUM", "尊享权益", "会员专场、主题导览与最高预约优先级"));
        }
        return benefits;
    }

    private MemberProfileDTO.BenefitDTO benefit(String code, String name, String description) {
        return MemberProfileDTO.BenefitDTO.builder().code(code).name(name).description(description).build();
    }

    private Member byUser(Long id) {
        return memberRepository.findByUserId(id)
                .orElseThrow(() -> new BusinessException(ResultCode.MEMBER_NOT_FOUND));
    }

    private Member byId(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.MEMBER_NOT_FOUND));
    }

    private BusinessException bad(String message) {
        return new BusinessException(ResultCode.BAD_REQUEST.getCode(), message);
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }

    private CardPlanDTO plan(String code) {
        return PLANS.stream().filter(item -> item.getPlanCode().equals(code)).findFirst()
                .orElseThrow(() -> bad("未知会员卡方案"));
    }

    private String level(int points) {
        return points >= 20_000 ? "DIAMOND" : points >= 5_000 ? "GOLD" : points >= 1_000 ? "SILVER" : "BRONZE";
    }

    private void sync(Member member) {
        member.setLevel(level(member.getTotalPoints()));
        memberRepository.updatePoints(member.getUserId(), member.getTotalPoints(), member.getAvailablePoints());
        memberRepository.updateLevel(member.getUserId(), member.getLevel());
    }

    private void record(Member member, int points, String type, String ref, String remark) {
        pointRecordRepository.save(PointRecord.builder()
                .userId(member.getUserId()).memberId(member.getId()).points(points)
                .type(type).refId(ref).remark(remark).createTime(LocalDateTime.now()).build());
    }

    private List<PointRecordDTO> dtos(List<PointRecord> records) {
        return records.stream().map(record -> PointRecordDTO.builder()
                .id(record.getId()).points(record.getPoints()).type(record.getType())
                .refId(record.getRefId()).remark(record.getRemark()).createTime(record.getCreateTime()).build())
                .collect(Collectors.toList());
    }

    private List<MemberMaintenanceRecordDTO> maintenanceDtos(List<MemberMaintenanceRecord> records) {
        return records.stream().map(record -> MemberMaintenanceRecordDTO.builder()
                .id(record.getId()).operatorId(record.getOperatorId()).actionType(record.getActionType())
                .reason(record.getReason()).beforeSnapshot(record.getBeforeSnapshot())
                .afterSnapshot(record.getAfterSnapshot()).createTime(record.getCreateTime()).build())
                .toList();
    }

    private void validateNoCardOverlap(List<MemberCardEntitlement> cards) {
        for (int i = 0; i < cards.size(); i++) {
            MemberCardEntitlement left = cards.get(i);
            for (int j = i + 1; j < cards.size(); j++) {
                MemberCardEntitlement right = cards.get(j);
                if (left.getServiceStartAt() == null || left.getExpireAt() == null
                        || right.getServiceStartAt() == null || right.getExpireAt() == null) continue;
                boolean overlaps = left.getServiceStartAt().isBefore(right.getExpireAt())
                        && right.getServiceStartAt().isBefore(left.getExpireAt());
                if (overlaps) throw bad("普通年卡与尊享年卡的计时区间不能重叠，请保持独立顺序");
            }
        }
    }

    private String maintenanceSnapshot(Member member, List<MemberCardEntitlement> cards) {
        String cardText = cards.stream()
                .map(card -> card.getCardType().name() + "[" + card.getServiceStartAt() + "~" + card.getExpireAt() + "]")
                .collect(Collectors.joining("；"));
        return "用户ID=" + member.getUserId() + "，入会时间=" + member.getJoinTime()
                + "，可用积分=" + member.getAvailablePoints() + "，年卡=" + (cardText.isBlank() ? "无" : cardText);
    }

    private void writeMaintenance(Long memberId, Long operatorId, String actionType, String reason,
                                  String beforeSnapshot, String afterSnapshot) {
        maintenanceRecordRepository.save(MemberMaintenanceRecord.builder()
                .memberId(memberId).operatorId(operatorId).actionType(actionType).reason(reason.trim())
                .beforeSnapshot(beforeSnapshot).afterSnapshot(afterSnapshot).createTime(LocalDateTime.now()).build());
    }
}
