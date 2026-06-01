package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.entity.Cart;
import com.catchdoll.server.entity.Goods;
import com.catchdoll.server.service.CartService;
import com.catchdoll.server.service.GoodsService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final GoodsService goodsService;

    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        List<Cart> list = cartService.list(
            new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
                .orderByDesc(Cart::getCreateTime)
        );

        if (list.isEmpty()) {
            return Result.success(Collections.emptyList());
        }

        Map<Long, Goods> goodsMap = goodsService.listByIds(
            list.stream().map(Cart::getGoodsId).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(Goods::getId, item -> item));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Cart cart : list) {
            Goods goods = goodsMap.get(cart.getGoodsId());
            if (goods == null) {
                continue;
            }

            Map<String, Object> item = new HashMap<>();
            item.put("id", cart.getId());
            item.put("goodsId", cart.getGoodsId());
            item.put("skuId", cart.getSkuId());
            item.put("quantity", cart.getQuantity());
            item.put("shopId", goods.getShopId());
            item.put("goodsName", goods.getGoodsName());
            item.put("goodsDesc", goods.getGoodsDesc());
            item.put("goodsCover", getCoverImage(goods));
            item.put("price", goods.getPrice());
            item.put("stock", goods.getStock());
            result.add(item);
        }

        return Result.success(result);
    }

    @PostMapping("/add")
    public Result<?> add(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        Long goodsId = Long.parseLong(params.get("goodsId").toString());
        Integer quantity = Integer.parseInt(params.getOrDefault("quantity", 1).toString());

        Goods goods = goodsService.getById(goodsId);
        if (goods == null || !Objects.equals(goods.getStatus(), 1)) {
            return Result.error("商品不存在或未上架");
        }
        if (quantity <= 0) {
            return Result.error("商品数量必须大于 0");
        }

        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId).eq(Cart::getGoodsId, goodsId);
        Cart existingCart = cartService.getOne(wrapper);

        if (existingCart != null) {
            existingCart.setQuantity(existingCart.getQuantity() + quantity);
            cartService.updateById(existingCart);
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setGoodsId(goodsId);
            cart.setQuantity(quantity);
            cartService.save(cart);
        }
        return Result.success();
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody Cart cart, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        Cart existing = cartService.getById(cart.getId());
        if (existing == null || !Objects.equals(existing.getUserId(), userId)) {
            return Result.error("购物车商品不存在");
        }
        if (cart.getQuantity() == null || cart.getQuantity() <= 0) {
            return Result.error("商品数量必须大于 0");
        }

        existing.setQuantity(cart.getQuantity());
        cartService.updateById(existing);
        return Result.success();
    }

    @DeleteMapping("/delete")
    public Result<?> delete(@RequestParam Long id, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        Cart existing = cartService.getById(id);
        if (existing == null || !Objects.equals(existing.getUserId(), userId)) {
            return Result.error("购物车商品不存在");
        }
        cartService.removeById(id);
        return Result.success();
    }

    @DeleteMapping("/clear")
    public Result<?> clear(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        cartService.remove(
            new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
        );
        return Result.success();
    }

    private Long getCurrentUserId(HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("未获取到用户身份");
        }
        return Long.parseLong(userId.toString());
    }

    private String getCoverImage(Goods goods) {
        if (goods.getImages() == null || goods.getImages().isBlank()) {
            return "";
        }
        return goods.getImages().split(",")[0].trim();
    }
}
