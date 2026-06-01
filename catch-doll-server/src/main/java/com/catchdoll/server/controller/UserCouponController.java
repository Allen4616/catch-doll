package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.entity.Coupon;
import com.catchdoll.server.entity.UserCoupon;
import com.catchdoll.server.service.CouponService;
import com.catchdoll.server.service.UserCouponService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/coupon")
@RequiredArgsConstructor
public class UserCouponController {

    private final UserCouponService userCouponService;
    private final CouponService couponService;

    @PostMapping("/receive")
    @Transactional
    public Result<?> receive(@RequestBody UserCoupon request, HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        Long couponId = request.getCouponId();

        Coupon coupon = couponService.getById(couponId);
        if (coupon == null) {
            return Result.error("优惠券不存在");
        }

        long count = userCouponService.count(
            new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getCouponId, couponId)
        );
        if (count > 0) {
            return Result.error("您已领取过该优惠券");
        }

        if (coupon.getRemainCount() == null || coupon.getRemainCount() <= 0) {
            return Result.error("优惠券已领完");
        }

        LocalDateTime now = LocalDateTime.now();
        if (coupon.getStartTime() != null && now.isBefore(coupon.getStartTime())) {
            return Result.error("优惠券暂未开始领取");
        }
        if (coupon.getEndTime() != null && now.isAfter(coupon.getEndTime())) {
            return Result.error("优惠券已过期");
        }

        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setCouponName(coupon.getCouponName());
        userCoupon.setCouponType(coupon.getCouponType());
        userCoupon.setCouponValue(coupon.getCouponValue());
        userCoupon.setMinAmount(coupon.getMinAmount());
        userCoupon.setStartTime(coupon.getStartTime());
        userCoupon.setEndTime(coupon.getEndTime());
        userCoupon.setStatus(0);
        userCouponService.save(userCoupon);

        coupon.setRemainCount(coupon.getRemainCount() - 1);
        couponService.updateById(coupon);

        return Result.success(userCoupon);
    }

    @GetMapping("/my")
    public Result<Page<UserCoupon>> myCoupons(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        Page<UserCoupon> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCoupon::getUserId, userId);
        if (status != null) {
            wrapper.eq(UserCoupon::getStatus, status);
        }
        wrapper.orderByDesc(UserCoupon::getCreateTime);
        return Result.success(userCouponService.page(pageParam, wrapper));
    }

    @GetMapping("/available")
    public Result<List<UserCoupon>> availableCoupons(
            @RequestParam BigDecimal orderAmount,
            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        LocalDateTime now = LocalDateTime.now();
        List<UserCoupon> list = userCouponService.list(
            new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getStatus, 0)
                .le(UserCoupon::getStartTime, now)
                .ge(UserCoupon::getEndTime, now)
                .apply("min_amount <= {0}", orderAmount)
                .orderByDesc(UserCoupon::getCouponValue)
        );
        return Result.success(list);
    }

    @PostMapping("/use")
    @Transactional
    public Result<?> useCoupon(@RequestBody UserCoupon request, HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        boolean success = userCouponService.update()
            .eq("id", request.getId())
            .eq("user_id", userId)
            .eq("status", 0)
            .set("status", 1)
            .set("used_time", LocalDateTime.now())
            .set("order_id", request.getOrderId())
            .update();

        if (!success) {
            return Result.error("优惠券不可使用或不存在");
        }

        return Result.success();
    }

    private Long getCurrentUserId(HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("未获取到用户身份");
        }
        return Long.parseLong(userId.toString());
    }
}
