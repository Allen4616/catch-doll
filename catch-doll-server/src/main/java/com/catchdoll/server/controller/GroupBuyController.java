package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.entity.GroupBuyActivity;
import com.catchdoll.server.entity.Goods;
import com.catchdoll.server.service.GroupBuyActivityService;
import com.catchdoll.server.service.GoodsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/group")
@RequiredArgsConstructor
public class GroupBuyController {

    private final GroupBuyActivityService groupService;
    private final GoodsService goodsService;

    /**
     * 拼团活动列表
     */
    @GetMapping("/list")
    public Result<Page<GroupBuyActivity>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        Page<GroupBuyActivity> pageParam = new Page<>(page, size);
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<GroupBuyActivity>()
                .orderByDesc(GroupBuyActivity::getStartTime);
        if (status != null) {
            wrapper.eq(GroupBuyActivity::getStatus, status);
        }
        return Result.success(groupService.page(pageParam, wrapper));
    }

    /**
     * 获取进行中的拼团活动
     */
    @GetMapping("/active")
    public Result<List<Map<String, Object>>> active() {
        List<GroupBuyActivity> activities = groupService.getActiveList();
        List<Map<String, Object>> result = new ArrayList<>();
        for (GroupBuyActivity activity : activities) {
            Goods goods = goodsService.getById(activity.getGoodsId());
            if (goods != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", activity.getId());
                item.put("activityName", activity.getActivityName());
                item.put("goodsId", goods.getId());
                item.put("goodsName", goods.getGoodsName());
                item.put("coverImage", goods.getImages() != null ? goods.getImages().split(",")[0] : "");
                item.put("groupPrice", activity.getGroupPrice());
                item.put("originalPrice", activity.getOriginalPrice());
                item.put("requiredCount", activity.getRequiredCount());
                item.put("expireHours", activity.getExpireHours());
                item.put("startTime", activity.getStartTime());
                item.put("endTime", activity.getEndTime());
                result.add(item);
            }
        }
        return Result.success(result);
    }

    /**
     * 拼团活动详情
     */
    @GetMapping("/detail")
    public Result<Map<String, Object>> detail(@RequestParam Long id) {
        GroupBuyActivity activity = groupService.getById(id);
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
     * 创建拼团活动
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody GroupBuyActivity activity) {
        if (activity.getGoodsId() == null) {
            return Result.error("请选择商品");
        }
        Goods goods = goodsService.getById(activity.getGoodsId());
        if (goods == null) {
            return Result.error("商品不存在");
        }
        activity.setOriginalPrice(goods.getPrice());
        activity.setStatus(0);
        groupService.save(activity);
        return Result.success();
    }

    /**
     * 更新拼团活动
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody GroupBuyActivity activity) {
        groupService.updateById(activity);
        return Result.success();
    }

    /**
     * 删除拼团活动
     */
    @DeleteMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        groupService.removeById(id);
        return Result.success();
    }
}