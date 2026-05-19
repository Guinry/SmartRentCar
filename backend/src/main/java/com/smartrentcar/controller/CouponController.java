package com.smartrentcar.controller;

import com.smartrentcar.common.ApiResponse;
import com.smartrentcar.domain.entity.Coupon;
import com.smartrentcar.domain.entity.UserCoupon;
import com.smartrentcar.security.SecurityUtils;
import com.smartrentcar.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
public class CouponController {
    private final CouponService couponService;

    @GetMapping
    public ApiResponse<List<Coupon>> list() {
        return ApiResponse.ok(couponService.listActive());
    }

    @GetMapping("/my")
    public ApiResponse<List<UserCoupon>> myCoupons() {
        return ApiResponse.ok(couponService.myCoupons(SecurityUtils.currentUserId()));
    }

    @PostMapping("/{id}/claim")
    public ApiResponse<UserCoupon> claim(@PathVariable Long id) {
        return ApiResponse.ok(couponService.claim(SecurityUtils.currentUserId(), id));
    }
}

