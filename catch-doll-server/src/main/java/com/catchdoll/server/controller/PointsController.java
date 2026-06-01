package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.entity.PointsGoods;
import com.catchdoll.server.entity.PointsRecord;
import com.catchdoll.server.entity.UserPoints;
import com.catchdoll.server.mapper.PointsRecordMapper;
import com.catchdoll.server.service.AuthService;
import com.catchdoll.server.service.PointsGoodsService;
import com.catchdoll.server.service.UserPointsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/points")
@RequiredArgsConstructor
public class PointsController {

    private final UserPointsService userPointsService;
    private final PointsRecordMapper pointsRecordMapper;
    private final PointsGoodsService pointsGoodsService;
    private final AuthService authService;

    @GetMapping("/my")
    public Result<UserPoints> myPoints() {
        Long userId = authService.currentUserId();
        UserPoints userPoints = userPointsService.getByUserId(userId);
        if (userPoints == null) {
            userPoints = new UserPoints();
            userPoints.setUserId(userId);
            userPoints.setPoints(0);
            userPoints.setTotalPoints(0);
        }
        return Result.success(userPoints);
    }

    @GetMapping("/record")
    public Result<Page<PointsRecord>> records(
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) Integer bizType
    ) {
        Long userId = authService.currentUserId();
        Page<PointsRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<PointsRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointsRecord::getUserId, userId);
        if (bizType != null) {
            wrapper.eq(PointsRecord::getBizType, bizType);
        }
        wrapper.orderByDesc(PointsRecord::getCreateTime);
        return Result.success(pointsRecordMapper.selectPage(pageParam, wrapper));
    }

    @GetMapping("/goods/list")
    public Result<Page<PointsGoods>> goodsList(
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) Integer status
    ) {
        authService.requireAdmin();
        return Result.success(pointsGoodsService.getPage(page, size, status));
    }

    @GetMapping("/goods/active")
    public Result<List<PointsGoods>> activeGoods() {
        return Result.success(pointsGoodsService.getExchangeableList());
    }

    @GetMapping("/goods/detail")
    public Result<PointsGoods> goodsDetail(@RequestParam Long id) {
        return Result.success(pointsGoodsService.getById(id));
    }

    @PostMapping("/goods/add")
    public Result<?> addGoods(@RequestBody PointsGoods goods) {
        authService.requireAdmin();
        goods.setStatus(0);
        goods.setExchangeCount(0);
        pointsGoodsService.save(goods);
        return Result.success();
    }

    @PutMapping("/goods/update")
    public Result<?> updateGoods(@RequestBody PointsGoods goods) {
        authService.requireAdmin();
        pointsGoodsService.updateById(goods);
        return Result.success();
    }

    @DeleteMapping("/goods/delete")
    public Result<?> deleteGoods(@RequestParam Long id) {
        authService.requireAdmin();
        pointsGoodsService.removeById(id);
        return Result.success();
    }

    @PutMapping("/goods/status")
    public Result<?> updateGoodsStatus(@RequestBody Map<String, Object> params) {
        authService.requireAdmin();
        Long id = Long.parseLong(params.get("id").toString());
        Integer status = Integer.parseInt(params.get("status").toString());
        PointsGoods goods = new PointsGoods();
        goods.setId(id);
        goods.setStatus(status);
        pointsGoodsService.updateById(goods);
        return Result.success();
    }

    @PostMapping("/exchange")
    public Result<?> exchange(@RequestBody Map<String, Object> params) {
        Long userId = authService.currentUserId();
        Long goodsId = Long.parseLong(params.get("goodsId").toString());
        PointsGoods goods = pointsGoodsService.getById(goodsId);
        if (goods == null) {
            return Result.error("商品不存在");
        }
        if (goods.getStatus() != 1) {
            return Result.error("商品不可兑换");
        }
        if (goods.getStock() <= 0) {
            return Result.error("商品库存不足");
        }

        UserPoints userPoints = userPointsService.getByUserId(userId);
        if (userPoints == null || userPoints.getPoints() < goods.getPointsPrice()) {
            return Result.error("积分不足");
        }

        userPoints.setPoints(userPoints.getPoints() - goods.getPointsPrice());
        userPointsService.updateById(userPoints);
        pointsGoodsService.deductStock(goodsId);
        return Result.success("兑换成功");
    }
}
