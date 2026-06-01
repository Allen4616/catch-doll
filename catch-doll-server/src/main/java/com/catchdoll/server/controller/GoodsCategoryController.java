package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.entity.GoodsCategory;
import com.catchdoll.server.service.AuthService;
import com.catchdoll.server.service.GoodsCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
public class GoodsCategoryController {

    private final GoodsCategoryService goodsCategoryService;
    private final AuthService authService;

    @GetMapping("/list")
    public Result<List<GoodsCategory>> list() {
        List<GoodsCategory> list = goodsCategoryService.list(
            new LambdaQueryWrapper<GoodsCategory>().orderByAsc(GoodsCategory::getSort)
        );
        return Result.success(list == null ? new ArrayList<>() : list);
    }

    @GetMapping("/tree")
    public Result<List<GoodsCategory>> tree() {
        List<GoodsCategory> all = goodsCategoryService.list(
            new LambdaQueryWrapper<GoodsCategory>()
                .eq(GoodsCategory::getStatus, 1)
                .orderByAsc(GoodsCategory::getSort)
        );
        return Result.success(buildTree(all == null ? new ArrayList<>() : all));
    }

    @GetMapping("/all")
    public Result<List<GoodsCategory>> allCategories() {
        List<GoodsCategory> list = goodsCategoryService.list(
            new LambdaQueryWrapper<GoodsCategory>()
                .eq(GoodsCategory::getStatus, 1)
                .orderByAsc(GoodsCategory::getSort)
        );
        return Result.success(list == null ? new ArrayList<>() : list);
    }

    @GetMapping("/detail")
    public Result<GoodsCategory> detail(@RequestParam Long id) {
        return Result.success(goodsCategoryService.getById(id));
    }

    @PostMapping("/add")
    public Result<?> add(@RequestBody GoodsCategory category) {
        authService.requireAdmin();
        goodsCategoryService.save(category);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody GoodsCategory category) {
        authService.requireAdmin();
        goodsCategoryService.updateById(category);
        return Result.success();
    }

    @DeleteMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        authService.requireAdmin();
        Long count = goodsCategoryService.count(
            new LambdaQueryWrapper<GoodsCategory>().eq(GoodsCategory::getParentId, id)
        );
        if (count > 0) {
            return Result.error("请先删除子分类");
        }
        goodsCategoryService.removeById(id);
        return Result.success();
    }

    @PutMapping("/status")
    public Result<?> updateStatus(@RequestBody GoodsCategory category) {
        authService.requireAdmin();
        GoodsCategory existing = goodsCategoryService.getById(category.getId());
        if (existing == null) {
            return Result.error("分类不存在");
        }
        existing.setStatus(category.getStatus());
        goodsCategoryService.updateById(existing);
        return Result.success();
    }

    private List<GoodsCategory> buildTree(List<GoodsCategory> list) {
        Map<Long, List<GoodsCategory>> childrenByParent = list.stream()
            .collect(Collectors.groupingBy(c -> c.getParentId() == null ? 0L : c.getParentId()));
        return buildChildren(0L, childrenByParent);
    }

    private List<GoodsCategory> buildChildren(Long parentId, Map<Long, List<GoodsCategory>> childrenByParent) {
        return childrenByParent.getOrDefault(parentId, new ArrayList<>()).stream()
            .sorted(Comparator.comparing(GoodsCategory::getSort, Comparator.nullsLast(Integer::compareTo)))
            .peek(category -> category.setChildren(buildChildren(category.getId(), childrenByParent)))
            .toList();
    }
}
