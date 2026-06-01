package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.entity.HomeModule;
import com.catchdoll.server.service.AuthService;
import com.catchdoll.server.service.HomeModuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/home/module")
@RequiredArgsConstructor
public class HomeModuleController {

    private final HomeModuleService homeModuleService;
    private final AuthService authService;

    @GetMapping("/active")
    public Result<List<HomeModule>> active() {
        LocalDateTime now = LocalDateTime.now();
        List<HomeModule> modules = homeModuleService.list(
            new LambdaQueryWrapper<HomeModule>()
                .eq(HomeModule::getStatus, 1)
                .and(wrapper -> wrapper.isNull(HomeModule::getStartTime).or().le(HomeModule::getStartTime, now))
                .and(wrapper -> wrapper.isNull(HomeModule::getEndTime).or().ge(HomeModule::getEndTime, now))
                .orderByAsc(HomeModule::getSort)
                .orderByAsc(HomeModule::getId)
        );
        return Result.success(modules);
    }

    @GetMapping("/list")
    public Result<Page<HomeModule>> list(
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) String moduleType,
        @RequestParam(required = false) Integer status
    ) {
        authService.requireAdmin();
        LambdaQueryWrapper<HomeModule> wrapper = new LambdaQueryWrapper<>();
        if (moduleType != null && !moduleType.isBlank()) {
            wrapper.eq(HomeModule::getModuleType, moduleType);
        }
        if (status != null) {
            wrapper.eq(HomeModule::getStatus, status);
        }
        wrapper.orderByAsc(HomeModule::getSort).orderByDesc(HomeModule::getUpdateTime);
        return Result.success(homeModuleService.page(new Page<>(page, size), wrapper));
    }

    @PostMapping("/add")
    public Result<?> add(@RequestBody HomeModule module) {
        authService.requireAdmin();
        prepare(module);
        homeModuleService.save(module);
        return Result.success(module);
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody HomeModule module) {
        authService.requireAdmin();
        prepare(module);
        homeModuleService.updateById(module);
        return Result.success(module);
    }

    @PutMapping("/status")
    public Result<?> status(@RequestBody Map<String, Object> params) {
        authService.requireAdmin();
        HomeModule module = new HomeModule();
        module.setId(Long.parseLong(params.get("id").toString()));
        module.setStatus(Integer.parseInt(params.get("status").toString()));
        homeModuleService.updateById(module);
        return Result.success();
    }

    @PutMapping("/sort")
    public Result<?> sort(@RequestBody Map<String, Object> params) {
        authService.requireAdmin();
        Object rawItems = params.get("items");
        if (!(rawItems instanceof List<?> items)) {
            return Result.error("排序项不能为空");
        }
        for (Object rawItem : items) {
            if (!(rawItem instanceof Map<?, ?> item)) {
                return Result.error("排序项格式错误");
            }
            HomeModule module = new HomeModule();
            module.setId(toLong(item.get("id")));
            module.setSort(toInteger(item.get("sort")));
            homeModuleService.updateById(module);
        }
        return Result.success();
    }

    @PostMapping("/copy")
    public Result<?> copy(@RequestParam Long id) {
        authService.requireAdmin();
        HomeModule source = homeModuleService.getById(id);
        if (source == null) {
            return Result.error("模块不存在");
        }

        HomeModule copy = new HomeModule();
        copy.setId(null);
        copy.setModuleCode("home-" + source.getModuleType().toLowerCase() + "-copy-" + System.currentTimeMillis());
        copy.setModuleType(source.getModuleType());
        copy.setTitle((source.getTitle() == null ? "" : source.getTitle()) + "副本");
        copy.setSubTitle(source.getSubTitle());
        copy.setContentJson(source.getContentJson());
        copy.setSort(source.getSort() == null ? 100 : source.getSort() + 1);
        copy.setStatus(source.getStatus());
        copy.setStartTime(source.getStartTime());
        copy.setEndTime(source.getEndTime());
        prepare(copy);
        homeModuleService.save(copy);
        return Result.success(copy);
    }

    @DeleteMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        authService.requireAdmin();
        homeModuleService.removeById(id);
        return Result.success();
    }

    private void prepare(HomeModule module) {
        if (module.getModuleType() == null || module.getModuleType().isBlank()) {
            throw new IllegalArgumentException("模块类型不能为空");
        }
        if (module.getModuleCode() == null || module.getModuleCode().isBlank()) {
            module.setModuleCode("home-" + module.getModuleType().toLowerCase() + "-" + System.currentTimeMillis());
        }
        if (module.getContentJson() == null || module.getContentJson().isBlank()) {
            module.setContentJson("{}");
        }
        if (module.getSort() == null) {
            module.setSort(100);
        }
        if (module.getStatus() == null) {
            module.setStatus(1);
        }
    }

    private Long toLong(Object value) {
        if (value == null) {
            throw new IllegalArgumentException("id不能为空");
        }
        return Long.parseLong(value.toString());
    }

    private Integer toInteger(Object value) {
        if (value == null) {
            throw new IllegalArgumentException("sort不能为空");
        }
        return Integer.parseInt(value.toString());
    }
}
