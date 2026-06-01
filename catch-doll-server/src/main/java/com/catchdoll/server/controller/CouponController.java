package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.entity.Coupon;
import com.catchdoll.server.service.AuthService;
import com.catchdoll.server.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/coupon")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;
    private final AuthService authService;

    @GetMapping("/list")
    public Result<Page<Coupon>> list(
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) Integer status
    ) {
        authService.requireAdmin();
        Page<Coupon> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Coupon::getStatus, status);
        }
        wrapper.orderByDesc(Coupon::getCreateTime);
        return Result.success(couponService.page(pageParam, wrapper));
    }

    @GetMapping("/detail")
    public Result<Coupon> detail(@RequestParam Long id) {
        authService.requireAdmin();
        return Result.success(couponService.getById(id));
    }

    @PostMapping("/add")
    public Result<?> add(@RequestBody Coupon coupon) {
        authService.requireAdmin();
        coupon.setCreateTime(LocalDateTime.now());
        couponService.save(coupon);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody Coupon coupon) {
        authService.requireAdmin();
        couponService.updateById(coupon);
        return Result.success();
    }

    @DeleteMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        authService.requireAdmin();
        couponService.removeById(id);
        return Result.success();
    }

    @PutMapping("/status")
    public Result<?> updateStatus(@RequestBody Coupon coupon) {
        authService.requireAdmin();
        Coupon existing = couponService.getById(coupon.getId());
        if (existing == null) {
            return Result.error("优惠券不存在");
        }
        existing.setStatus(coupon.getStatus());
        couponService.updateById(existing);
        return Result.success();
    }

    @GetMapping("/all")
    public Result<List<Coupon>> all() {
        List<Coupon> list = couponService.list(
            new LambdaQueryWrapper<Coupon>()
                .eq(Coupon::getStatus, 1)
                .gt(Coupon::getRemainCount, 0)
                .le(Coupon::getStartTime, LocalDateTime.now())
                .ge(Coupon::getEndTime, LocalDateTime.now())
        );
        return Result.success(list);
    }
}
