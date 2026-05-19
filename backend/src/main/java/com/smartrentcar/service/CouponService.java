package com.smartrentcar.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartrentcar.common.BusinessException;
import com.smartrentcar.domain.constant.Statuses;
import com.smartrentcar.domain.entity.Coupon;
import com.smartrentcar.domain.entity.UserCoupon;
import com.smartrentcar.dto.coupon.CouponCreateRequest;
import com.smartrentcar.mapper.CouponMapper;
import com.smartrentcar.mapper.UserCouponMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponService {
    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;

    public List<Coupon> listActive() {
        return Sorts.desc(couponMapper.selectList(new LambdaQueryWrapper<Coupon>().eq(Coupon::getStatus, Statuses.ACTIVE)), Coupon::getId);
    }

    public List<UserCoupon> myCoupons(Long userId) {
        return Sorts.desc(userCouponMapper.selectList(new LambdaQueryWrapper<UserCoupon>().eq(UserCoupon::getUserId, userId)), UserCoupon::getId);
    }

    @Transactional
    public UserCoupon claim(Long userId, Long couponId) {
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null || !Statuses.ACTIVE.equals(coupon.getStatus())) {
            throw new BusinessException("优惠券不可领取");
        }
        if (coupon.getClaimedQuantity() >= coupon.getTotalQuantity()) {
            throw new BusinessException("优惠券已领完");
        }
        Long exists = userCouponMapper.selectCount(new LambdaQueryWrapper<UserCoupon>().eq(UserCoupon::getUserId, userId).eq(UserCoupon::getCouponId, couponId));
        if (exists > 0) {
            throw new BusinessException("你已经领取过该优惠券");
        }
        coupon.setClaimedQuantity(coupon.getClaimedQuantity() + 1);
        couponMapper.updateById(coupon);
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setStatus(Statuses.UNUSED);
        userCouponMapper.insert(userCoupon);
        return userCoupon;
    }

    public Coupon create(CouponCreateRequest request) {
        Coupon coupon = new Coupon();
        coupon.setTitle(request.getTitle());
        coupon.setDescription(request.getDescription());
        coupon.setType(request.getType());
        coupon.setDiscountAmount(request.getDiscountAmount());
        coupon.setThresholdAmount(request.getThresholdAmount());
        coupon.setTotalQuantity(request.getTotalQuantity());
        coupon.setClaimedQuantity(0);
        coupon.setStartAt(request.getStartAt() == null ? LocalDateTime.now().minusDays(1) : request.getStartAt());
        coupon.setEndAt(request.getEndAt() == null ? LocalDateTime.now().plusMonths(3) : request.getEndAt());
        coupon.setStatus(Statuses.ACTIVE);
        couponMapper.insert(coupon);
        return coupon;
    }
}
