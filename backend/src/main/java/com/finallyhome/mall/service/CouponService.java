package com.finallyhome.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.finallyhome.mall.dto.MallDtos.CouponView;
import com.finallyhome.mall.dto.MallDtos.UserCouponView;
import com.finallyhome.mall.entity.Coupon;
import com.finallyhome.mall.entity.UserCoupon;
import com.finallyhome.mall.mapper.CouponMapper;
import com.finallyhome.mall.mapper.UserCouponMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CouponService {
    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;

    public CouponService(CouponMapper couponMapper, UserCouponMapper userCouponMapper) {
        this.couponMapper = couponMapper;
        this.userCouponMapper = userCouponMapper;
    }

    public List<CouponView> center(Long userId) {
        return couponMapper.selectList(new QueryWrapper<Coupon>()
                        .eq("enabled", true)
                        .orderByAsc("threshold_amount")
                        .orderByDesc("discount_amount"))
                .stream()
                .map(coupon -> toCouponView(coupon, userId))
                .toList();
    }

    public List<UserCouponView> mine(Long userId, BigDecimal orderAmount) {
        return userCouponMapper.selectList(new QueryWrapper<UserCoupon>()
                        .eq("user_id", userId)
                        .orderByAsc("status")
                        .orderByDesc("claimed_at"))
                .stream()
                .map(userCoupon -> toUserCouponView(userCoupon, orderAmount))
                .toList();
    }

    @Transactional
    public UserCouponView claim(Long userId, Long couponId) {
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null || !Boolean.TRUE.equals(coupon.enabled)) {
            throw new IllegalArgumentException("优惠券不存在或已下架");
        }
        LocalDateTime now = LocalDateTime.now();
        if (coupon.startAt != null && coupon.startAt.isAfter(now)) {
            throw new IllegalArgumentException("优惠券活动尚未开始");
        }
        if (coupon.endAt != null && coupon.endAt.isBefore(now)) {
            throw new IllegalArgumentException("优惠券已过期");
        }
        if (coupon.totalCount != null && coupon.totalCount > 0 && coupon.claimedCount >= coupon.totalCount) {
            throw new IllegalArgumentException("优惠券已被领完");
        }
        Long existed = userCouponMapper.selectCount(new QueryWrapper<UserCoupon>()
                .eq("user_id", userId)
                .eq("coupon_id", couponId));
        if (existed > 0) {
            throw new IllegalArgumentException("您已经领取过该优惠券");
        }
        int rows = couponMapper.update(null, new UpdateWrapper<Coupon>()
                .setSql("claimed_count = claimed_count + 1")
                .eq("id", couponId)
                .and(wrapper -> wrapper.eq("total_count", 0).or().gtSql("total_count", "claimed_count")));
        if (rows == 0) {
            throw new IllegalArgumentException("优惠券已被领完");
        }
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.userId = userId;
        userCoupon.couponId = couponId;
        userCoupon.status = "UNUSED";
        userCouponMapper.insert(userCoupon);
        return toUserCouponView(userCouponMapper.selectById(userCoupon.id), null);
    }

    public UserCoupon requireUsable(Long userId, Long userCouponId, BigDecimal orderAmount) {
        UserCoupon userCoupon = userCouponMapper.selectById(userCouponId);
        if (userCoupon == null || !userCoupon.userId.equals(userId)) {
            throw new IllegalArgumentException("优惠券不存在");
        }
        if (!"UNUSED".equals(userCoupon.status)) {
            throw new IllegalArgumentException("优惠券不可使用");
        }
        Coupon coupon = couponMapper.selectById(userCoupon.couponId);
        if (coupon == null || !Boolean.TRUE.equals(coupon.enabled)) {
            throw new IllegalArgumentException("优惠券已失效");
        }
        if (!isActive(coupon, LocalDateTime.now())) {
            throw new IllegalArgumentException("优惠券已失效");
        }
        if (orderAmount.compareTo(coupon.thresholdAmount) < 0) {
            throw new IllegalArgumentException("订单金额未达到优惠券使用门槛");
        }
        return userCoupon;
    }

    public BigDecimal discountOf(UserCoupon userCoupon) {
        Coupon coupon = couponMapper.selectById(userCoupon.couponId);
        return coupon == null ? BigDecimal.ZERO : coupon.discountAmount;
    }

    public void markUsed(UserCoupon userCoupon, Long orderId) {
        userCoupon.status = "USED";
        userCoupon.orderId = orderId;
        userCoupon.usedAt = LocalDateTime.now();
        userCouponMapper.updateById(userCoupon);
    }

    public void releaseForOrder(Long userId, Long orderId) {
        List<UserCoupon> userCoupons = userCouponMapper.selectList(new QueryWrapper<UserCoupon>()
                .eq("user_id", userId)
                .eq("order_id", orderId)
                .eq("status", "USED"));
        for (UserCoupon userCoupon : userCoupons) {
            userCoupon.status = "UNUSED";
            userCoupon.orderId = null;
            userCoupon.usedAt = null;
            userCouponMapper.updateById(userCoupon);
        }
    }

    private CouponView toCouponView(Coupon coupon, Long userId) {
        Boolean claimed = userId != null && userCouponMapper.selectCount(new QueryWrapper<UserCoupon>()
                .eq("user_id", userId)
                .eq("coupon_id", coupon.id)) > 0;
        return new CouponView(coupon.id, coupon.name, coupon.thresholdAmount, coupon.discountAmount, coupon.totalCount, coupon.claimedCount, coupon.enabled, coupon.startAt, coupon.endAt, claimed);
    }

    private UserCouponView toUserCouponView(UserCoupon userCoupon, BigDecimal orderAmount) {
        Coupon coupon = couponMapper.selectById(userCoupon.couponId);
        if (coupon == null) {
            return new UserCouponView(userCoupon.id, userCoupon.couponId, "已失效优惠券", BigDecimal.ZERO, BigDecimal.ZERO, "EXPIRED", userCoupon.orderId, userCoupon.claimedAt, userCoupon.usedAt, false);
        }
        boolean usable = "UNUSED".equals(userCoupon.status)
                && (orderAmount == null || orderAmount.compareTo(coupon.thresholdAmount) >= 0)
                && Boolean.TRUE.equals(coupon.enabled)
                && isActive(coupon, LocalDateTime.now());
        return new UserCouponView(userCoupon.id, coupon.id, coupon.name, coupon.thresholdAmount, coupon.discountAmount, userCoupon.status, userCoupon.orderId, userCoupon.claimedAt, userCoupon.usedAt, usable);
    }

    private boolean isActive(Coupon coupon, LocalDateTime now) {
        return (coupon.startAt == null || !coupon.startAt.isAfter(now))
                && (coupon.endAt == null || !coupon.endAt.isBefore(now));
    }
}
