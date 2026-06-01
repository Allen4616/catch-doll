package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.entity.Banner;
import com.catchdoll.server.service.AuthService;
import com.catchdoll.server.service.BannerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/banner")
@RequiredArgsConstructor
public class BannerController {

    private final BannerService bannerService;
    private final AuthService authService;

    @GetMapping("/list")
    public Result<List<Banner>> list() {
        List<Banner> list = bannerService.list(
            new LambdaQueryWrapper<Banner>()
                .eq(Banner::getStatus, 1)
                .orderByAsc(Banner::getSort)
        );
        return Result.success(list);
    }

    @PostMapping("/add")
    public Result<?> add(@RequestBody Banner banner) {
        authService.requireAdmin();
        bannerService.save(banner);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody Banner banner) {
        authService.requireAdmin();
        bannerService.updateById(banner);
        return Result.success();
    }

    @DeleteMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        authService.requireAdmin();
        bannerService.removeById(id);
        return Result.success();
    }
}
