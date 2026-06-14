package com.finallyhome.mall.controller;

import com.finallyhome.mall.common.ApiResponse;
import com.finallyhome.mall.dto.MallDtos.CouponView;
import com.finallyhome.mall.dto.MallDtos.UserCouponView;
import com.finallyhome.mall.security.SecurityUtils;
import com.finallyhome.mall.service.CouponService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/coupons")
public class CouponController {
    private final CouponService couponService;

    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    @GetMapping
    public ApiResponse<List<CouponView>> center() {
        return ApiResponse.ok(couponService.center(SecurityUtils.currentUserIdOrNull()));
    }

    @GetMapping("/mine")
    public ApiResponse<List<UserCouponView>> mine(@RequestParam(required = false) BigDecimal orderAmount) {
        return ApiResponse.ok(couponService.mine(SecurityUtils.currentUserId(), orderAmount));
    }

    @PostMapping("/{couponId}/claim")
    public ApiResponse<UserCouponView> claim(@PathVariable Long couponId) {
        return ApiResponse.ok(couponService.claim(SecurityUtils.currentUserId(), couponId));
    }
}
