package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.entity.ShopInfo;
import com.catchdoll.server.service.AuthService;
import com.catchdoll.server.service.ShopInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/shop")
@RequiredArgsConstructor
public class ShopController {

    private final ShopInfoService shopInfoService;
    private final AuthService authService;

    @GetMapping("/list")
    public Result<Page<ShopInfo>> list(
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) Integer auditStatus,
        @RequestParam(required = false) String keyword
    ) {
        authService.requireAdmin();
        Page<ShopInfo> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<ShopInfo> wrapper = new LambdaQueryWrapper<>();
        if (auditStatus != null) {
            wrapper.eq(ShopInfo::getAuditStatus, auditStatus);
        }
        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(ShopInfo::getShopName, keyword);
        }
        wrapper.orderByDesc(ShopInfo::getCreateTime);
        return Result.success(shopInfoService.page(pageParam, wrapper));
    }

    @GetMapping("/detail")
    public Result<ShopInfo> detail(@RequestParam Long id) {
        authService.requireAdmin();
        return Result.success(shopInfoService.getById(id));
    }

    @PostMapping("/apply")
    public Result<?> apply(@RequestBody ShopInfo shop) {
        shop.setUserId(authService.currentUserId());
        shop.setAuditStatus(0);
        shop.setCreateTime(LocalDateTime.now());
        shopInfoService.save(shop);
        return Result.success();
    }

    @PutMapping("/audit")
    public Result<?> audit(@RequestBody ShopInfo shop) {
        authService.requireAdmin();
        ShopInfo existing = shopInfoService.getById(shop.getId());
        if (existing == null) {
            return Result.error("店铺不存在");
        }
        existing.setAuditStatus(shop.getAuditStatus());
        existing.setAuditRemark(shop.getAuditRemark());
        existing.setAuditTime(LocalDateTime.now());
        shopInfoService.updateById(existing);
        return Result.success();
    }

    @GetMapping("/my")
    public Result<ShopInfo> myShop() {
        ShopInfo shop = shopInfoService.getOne(
            new LambdaQueryWrapper<ShopInfo>().eq(ShopInfo::getUserId, authService.currentUserId())
        );
        return Result.success(shop);
    }
}
