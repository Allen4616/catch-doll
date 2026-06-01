package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.entity.SeckillActivity;
import com.catchdoll.server.entity.Goods;
import com.catchdoll.server.service.SeckillActivityService;
import com.catchdoll.server.service.GoodsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/seckill")
@RequiredArgsConstructor
public class SeckillController {

    private final SeckillActivityService seckillService;
    private final GoodsService goodsService;

    /**
     * 秒杀活动列表
     */
    @GetMapping("/list")
    public Result<Page<SeckillActivity>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        Page<SeckillActivity> pageParam = new Page<>(page, size);
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SeckillActivity>()
                .orderByDesc(SeckillActivity::getStartTime);
        if (status != null) {
            wrapper.eq(SeckillActivity::getStatus, status);
        }
        return Result.success(seckillService.page(pageParam, wrapper));
    }

    /**
     * 获取进行中的秒杀活动（用于首页展示）
     */
    @GetMapping("/active")
    public Result<List<Map<String, Object>>> active() {
        List<SeckillActivity> activities = seckillService.getActiveList();
        List<Map<String, Object>> result = new ArrayList<>();
        for (SeckillActivity activity : activities) {
            Goods goods = goodsService.getById(activity.getGoodsId());
            if (goods != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", activity.getId());
                item.put("activityName", activity.getActivityName());
                item.put("goodsId", goods.getId());
                item.put("goodsName", goods.getGoodsName());
                item.put("coverImage", goods.getImages() != null ? goods.getImages().split(",")[0] : "");
                item.put("seckillPrice", activity.getSeckillPrice());
                item.put("originalPrice", activity.getOriginalPrice());
                item.put("stock", activity.getStock() - activity.getSoldCount());
                item.put("limitPerUser", activity.getLimitPerUser());
                item.put("startTime", activity.getStartTime());
                item.put("endTime", activity.getEndTime());
                result.add(item);
            }
        }
        return Result.success(result);
    }

    /**
     * 秒杀活动详情
     */
    @GetMapping("/detail")
    public Result<Map<String, Object>> detail(@RequestParam Long id) {
        SeckillActivity activity = seckillService.getById(id);
        if (activity == null) {
            return Result.error("活动不存在");
        }
        Goods goods = goodsService.getById(activity.getGoodsId());
        Map<String, Object> result = new HashMap<>();
        result.put("activity", activity);
        if (goods != null) {
            result.put("goods", goods);
        }
        return Result.success(result);
    }

    /**
     * 创建秒杀活动
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody SeckillActivity activity) {
        // 验证商品存在
        if (activity.getGoodsId() == null) {
            return Result.error("请选择商品");
        }
        Goods goods = goodsService.getById(activity.getGoodsId());
        if (goods == null) {
            return Result.error("商品不存在");
        }
        activity.setOriginalPrice(goods.getPrice());
        activity.setSoldCount(0);
        activity.setStatus(0); // 未开始
        seckillService.save(activity);
        return Result.success();
    }

    /**
     * 更新秒杀活动
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody SeckillActivity activity) {
        seckillService.updateById(activity);
        return Result.success();
    }

    /**
     * 删除秒杀活动
     */
    @DeleteMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        seckillService.removeById(id);
        return Result.success();
    }

    /**
     * 更新活动状态
     */
    @PutMapping("/status")
    public Result<?> updateStatus(@RequestBody Map<String, Object> params) {
        Long id = Long.parseLong(params.get("id").toString());
        Integer status = Integer.parseInt(params.get("status").toString());
        SeckillActivity activity = new SeckillActivity();
        activity.setId(id);
        activity.setStatus(status);
        seckillService.updateById(activity);
        return Result.success();
    }
}