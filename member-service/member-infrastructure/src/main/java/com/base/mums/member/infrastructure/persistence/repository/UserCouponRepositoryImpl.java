package com.base.mums.member.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.mums.member.domain.coupon.UserCoupon;
import com.base.mums.member.domain.coupon.UserCouponRepository;
import com.base.mums.member.infrastructure.persistence.converter.UserCouponConverter;
import com.base.mums.member.infrastructure.persistence.mapper.UserCouponMapper;
import com.base.mums.member.infrastructure.persistence.po.UserCouponPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserCouponRepositoryImpl implements UserCouponRepository {

    private final UserCouponMapper userCouponMapper;
    private final UserCouponConverter userCouponConverter;

    @Override
    public UserCoupon save(UserCoupon coupon) {
        UserCouponPO po = userCouponConverter.toPO(coupon);
        if (po.getId() == null) {
            userCouponMapper.insert(po);
            po = userCouponMapper.selectById(po.getId());
        } else {
            userCouponMapper.updateById(po);
        }
        UserCoupon result = userCouponConverter.toDomain(po);
        if (po.getId() != null && result.getId() == null) result.setId(po.getId());
        return result;
    }

    @Override
    public Optional<UserCoupon> findById(Long id) {
        UserCouponPO po = userCouponMapper.selectById(id);
        return Optional.ofNullable(userCouponConverter.toDomain(po));
    }

    @Override
    public List<UserCoupon> findByUserId(Long userId) {
        LambdaQueryWrapper<UserCouponPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCouponPO::getUserId, userId);
        wrapper.orderByDesc(UserCouponPO::getCreateTime);
        List<UserCouponPO> poList = userCouponMapper.selectList(wrapper);
        return userCouponConverter.toDomainList(poList);
    }

    @Override
    public Optional<UserCoupon> findByCouponCode(String couponCode) {
        LambdaQueryWrapper<UserCouponPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCouponPO::getCouponCode, couponCode);
        UserCouponPO po = userCouponMapper.selectOne(wrapper);
        return Optional.ofNullable(userCouponConverter.toDomain(po));
    }

    @Override
    public int batchSave(List<UserCoupon> coupons) {
        List<UserCouponPO> poList = userCouponConverter.toPOList(coupons);
        int count = 0;
        for (UserCouponPO po : poList) {
            userCouponMapper.insert(po);
            count++;
        }
        return count;
    }

    @Override
    public int updateStatus(Long id, String status) {
        UserCouponPO po = new UserCouponPO();
        po.setId(id);
        po.setStatus(status);
        return userCouponMapper.updateById(po);
    }

    @Override
    public int markUsedIfUnused(Long id, String orderNo, java.time.LocalDateTime usedTime) {
        return userCouponMapper.markUsedIfUnused(id, orderNo, usedTime);
    }

    @Override
    public int releaseIfUsedByOrder(Long id, String orderNo) {
        return userCouponMapper.releaseIfUsedByOrder(id, orderNo);
    }

    @Override
    public int rebindUser(Long sourceUserId, Long targetUserId) {
        return userCouponMapper.rebindUser(sourceUserId, targetUserId);
    }
}
