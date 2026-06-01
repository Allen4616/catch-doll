package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.entity.Goods;
import com.catchdoll.server.entity.GoodsLadderPrice;
import com.catchdoll.server.service.AuthService;
import com.catchdoll.server.service.GoodsService;
import com.catchdoll.server.service.GoodsLadderPriceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/goods")
@RequiredArgsConstructor
public class GoodsController {

    private final GoodsService goodsService;
    private final GoodsLadderPriceService goodsLadderPriceService;
    private final AuthService authService;

    @GetMapping("/list")
    public Result<Page<Goods>> list(
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) Long categoryId,
        @RequestParam(required = false) Integer goodsType,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) Integer status,
        @RequestParam(required = false) BigDecimal minPrice,
        @RequestParam(required = false) BigDecimal maxPrice,
        @RequestParam(required = false) String conditionGrade,
        @RequestParam(required = false) String brand,
        @RequestParam(required = false) String province,
        @RequestParam(required = false) String city,
        @RequestParam(required = false) String deviceType,
        @RequestParam(required = false) String themeStyle,
        @RequestParam(required = false) Integer hasLights,
        @RequestParam(required = false) Integer controlSystem,
        @RequestParam(required = false) Integer clawAdjust,
        @RequestParam(defaultValue = "create_time") String sortBy
    ) {
        Page<Goods> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        if (categoryId != null) wrapper.eq(Goods::getCategoryId, categoryId);
        if (goodsType != null) wrapper.eq(Goods::getGoodsType, goodsType);
        if (keyword != null && !keyword.isBlank()) wrapper.like(Goods::getGoodsName, keyword);
        if (status != null) {
            wrapper.eq(Goods::getStatus, status);
        } else {
            wrapper.eq(Goods::getStatus, 1);
        }
        if (minPrice != null) wrapper.ge(Goods::getPrice, minPrice);
        if (maxPrice != null) wrapper.le(Goods::getPrice, maxPrice);
        if (conditionGrade != null && !conditionGrade.isBlank()) wrapper.eq(Goods::getConditionGrade, conditionGrade);
        if (brand != null && !brand.isBlank()) wrapper.eq(Goods::getBrand, brand);
        if (province != null && !province.isBlank()) wrapper.eq(Goods::getProvince, province);
        if (city != null && !city.isBlank()) wrapper.eq(Goods::getCity, city);
        if (deviceType != null && !deviceType.isBlank()) wrapper.eq(Goods::getDeviceType, deviceType);
        if (themeStyle != null && !themeStyle.isBlank()) wrapper.eq(Goods::getThemeStyle, themeStyle);
        if (hasLights != null) wrapper.eq(Goods::getHasLights, hasLights);
        if (controlSystem != null) wrapper.eq(Goods::getControlSystem, controlSystem);
        if (clawAdjust != null) wrapper.eq(Goods::getClawAdjust, clawAdjust);
        switch (sortBy) {
            case "price_asc" -> wrapper.orderByAsc(Goods::getPrice);
            case "price_desc" -> wrapper.orderByDesc(Goods::getPrice);
            case "sales" -> wrapper.orderByDesc(Goods::getSales);
            case "comprehensive" -> wrapper.orderByDesc(Goods::getSales)
                .orderByDesc(Goods::getViewCount)
                .orderByDesc(Goods::getCreateTime);
            default -> wrapper.orderByDesc(Goods::getCreateTime);
        }
        return Result.success(goodsService.page(pageParam, wrapper));
    }

    @GetMapping("/detail")
    public Result<Goods> detail(@RequestParam Long id) {
        Goods goods = goodsService.getById(id);
        if (goods == null) {
            return Result.error("商品不存在");
        }
        goods.setViewCount((goods.getViewCount() == null ? 0 : goods.getViewCount()) + 1);
        goodsService.updateById(goods);
        return Result.success(goods);
    }

    @GetMapping("/ladder/list")
    public Result<List<GoodsLadderPrice>> ladderList(@RequestParam Long goodsId) {
        Goods goods = goodsService.getById(goodsId);
        if (goods == null) {
            return Result.error("商品不存在");
        }
        List<GoodsLadderPrice> prices = goodsLadderPriceService.list(
            new LambdaQueryWrapper<GoodsLadderPrice>()
                .eq(GoodsLadderPrice::getGoodsId, goodsId)
                .orderByAsc(GoodsLadderPrice::getSort)
                .orderByAsc(GoodsLadderPrice::getStartQuantity)
        );
        return Result.success(prices);
    }

    @PostMapping("/ladder/save")
    public Result<?> saveLadder(@RequestBody GoodsLadderPrice price) {
        authService.requireMerchantOrAdmin();
        if (price.getGoodsId() == null) {
            return Result.error("商品不能为空");
        }
        Goods goods = goodsService.getById(price.getGoodsId());
        authService.assertGoodsAccess(goods);
        validateLadderPrice(price);
        goodsLadderPriceService.saveOrUpdate(price);
        goods.setLadderPricingEnabled(1);
        goodsService.updateById(goods);
        return Result.success();
    }

    @DeleteMapping("/ladder/delete")
    public Result<?> deleteLadder(@RequestParam Long id) {
        authService.requireMerchantOrAdmin();
        GoodsLadderPrice price = goodsLadderPriceService.getById(id);
        if (price == null) {
            return Result.error("阶梯价不存在");
        }
        Goods goods = goodsService.getById(price.getGoodsId());
        authService.assertGoodsAccess(goods);
        goodsLadderPriceService.removeById(id);
        long count = goodsLadderPriceService.count(
            new LambdaQueryWrapper<GoodsLadderPrice>().eq(GoodsLadderPrice::getGoodsId, goods.getId())
        );
        if (count == 0) {
            goods.setLadderPricingEnabled(0);
            goodsService.updateById(goods);
        }
        return Result.success();
    }

    @PostMapping("/add")
    public Result<?> add(@RequestBody Goods goods) {
        authService.requireMerchantOrAdmin();
        authService.assertShopAccess(goods.getShopId());
        goods.setStatus(0);
        goods.setSales(0);
        goods.setViewCount(0);
        goodsService.save(goods);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody Goods goods) {
        authService.requireMerchantOrAdmin();
        Goods existing = goodsService.getById(goods.getId());
        authService.assertGoodsAccess(existing);
        goods.setShopId(existing.getShopId());
        goodsService.updateById(goods);
        return Result.success();
    }

    @DeleteMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        authService.requireMerchantOrAdmin();
        Goods existing = goodsService.getById(id);
        authService.assertGoodsAccess(existing);
        goodsService.removeById(id);
        return Result.success();
    }

    @PutMapping("/status")
    public Result<?> updateStatus(@RequestBody Map<String, Object> params) {
        authService.requireMerchantOrAdmin();
        Long id = Long.parseLong(params.get("id").toString());
        Integer status = Integer.parseInt(params.get("status").toString());
        Goods existing = goodsService.getById(id);
        authService.assertGoodsAccess(existing);
        existing.setStatus(status);
        goodsService.updateById(existing);
        return Result.success();
    }

    @GetMapping("/recommend")
    public Result<?> recommend(@RequestParam(defaultValue = "10") Integer limit) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getStatus, 1)
            .orderByDesc(Goods::getSales)
            .last("LIMIT " + limit);
        return Result.success(goodsService.list(wrapper));
    }

    private void validateLadderPrice(GoodsLadderPrice price) {
        if (price.getStartQuantity() == null || price.getStartQuantity() <= 0) {
            throw new IllegalArgumentException("起始数量必须大于0");
        }
        if (price.getEndQuantity() != null && price.getEndQuantity() <= price.getStartQuantity()) {
            throw new IllegalArgumentException("截止数量必须大于起始数量");
        }
        if (price.getUnitPrice() == null || price.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("阶梯价必须大于0");
        }
        List<GoodsLadderPrice> existing = goodsLadderPriceService.list(
            new LambdaQueryWrapper<GoodsLadderPrice>().eq(GoodsLadderPrice::getGoodsId, price.getGoodsId())
        );
        existing.stream()
            .filter(item -> price.getId() == null || !item.getId().equals(price.getId()))
            .sorted(Comparator.comparing(GoodsLadderPrice::getStartQuantity))
            .forEach(item -> {
                int currentEnd = price.getEndQuantity() == null ? Integer.MAX_VALUE : price.getEndQuantity();
                int itemEnd = item.getEndQuantity() == null ? Integer.MAX_VALUE : item.getEndQuantity();
                boolean overlap = price.getStartQuantity() < itemEnd && item.getStartQuantity() < currentEnd;
                if (overlap) {
                    throw new IllegalArgumentException("阶梯价格区间不能重叠");
                }
            });
    }
}
