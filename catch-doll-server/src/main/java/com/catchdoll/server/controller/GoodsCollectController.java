package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.entity.Goods;
import com.catchdoll.server.entity.GoodsCollect;
import com.catchdoll.server.service.AuthService;
import com.catchdoll.server.service.GoodsCollectService;
import com.catchdoll.server.service.GoodsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/collect")
@RequiredArgsConstructor
public class GoodsCollectController {

    private final GoodsCollectService goodsCollectService;
    private final GoodsService goodsService;
    private final AuthService authService;

    @GetMapping("/list")
    public Result<Map<String, Object>> list() {
        Long userId = authService.currentUserId();
        List<GoodsCollect> collects = goodsCollectService.list(
            new LambdaQueryWrapper<GoodsCollect>()
                .eq(GoodsCollect::getUserId, userId)
                .orderByDesc(GoodsCollect::getCreateTime)
        );

        List<Map<String, Object>> goodsList = new ArrayList<>();
        for (GoodsCollect collect : collects) {
            Goods goods = goodsService.getById(collect.getGoodsId());
            if (goods != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("collectId", collect.getId());
                item.put("goodsId", goods.getId());
                item.put("goodsName", goods.getGoodsName());
                item.put("price", goods.getPrice());
                item.put("originalPrice", goods.getOriginalPrice());
                item.put("images", goods.getImages());
                item.put("sales", goods.getSales());
                item.put("createTime", collect.getCreateTime());
                goodsList.add(item);
            }
        }
        Map<String, Object> data = new HashMap<>();
        data.put("list", goodsList);
        data.put("total", goodsList.size());
        return Result.success(data);
    }

    @GetMapping("/check")
    public Result<Boolean> check(@RequestParam Long goodsId) {
        Long userId = authService.currentUserId();
        long count = goodsCollectService.count(
            new LambdaQueryWrapper<GoodsCollect>()
                .eq(GoodsCollect::getUserId, userId)
                .eq(GoodsCollect::getGoodsId, goodsId)
        );
        return Result.success(count > 0);
    }

    @PostMapping("/add")
    public Result<?> add(@RequestBody Map<String, Object> params) {
        Long userId = authService.currentUserId();
        Long goodsId = Long.parseLong(params.get("goodsId").toString());
        long count = goodsCollectService.count(
            new LambdaQueryWrapper<GoodsCollect>()
                .eq(GoodsCollect::getUserId, userId)
                .eq(GoodsCollect::getGoodsId, goodsId)
        );
        if (count > 0) {
            return Result.error("商品已收藏");
        }
        Goods goods = goodsService.getById(goodsId);
        if (goods == null) {
            return Result.error("商品不存在");
        }
        GoodsCollect collect = new GoodsCollect();
        collect.setUserId(userId);
        collect.setGoodsId(goodsId);
        goodsCollectService.save(collect);
        return Result.success();
    }

    @DeleteMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        Long userId = authService.currentUserId();
        GoodsCollect collect = goodsCollectService.getById(id);
        if (collect == null || !userId.equals(collect.getUserId())) {
            return Result.error(403, "无权取消该收藏");
        }
        goodsCollectService.removeById(id);
        return Result.success();
    }

    @DeleteMapping("/batch")
    public Result<?> batchDelete(@RequestBody Map<String, Object> params) {
        Long userId = authService.currentUserId();
        @SuppressWarnings("unchecked")
        List<Long> goodsIds = (List<Long>) params.get("goodsIds");
        goodsCollectService.remove(
            new LambdaQueryWrapper<GoodsCollect>()
                .eq(GoodsCollect::getUserId, userId)
                .in(GoodsCollect::getGoodsId, goodsIds)
        );
        return Result.success();
    }
}
