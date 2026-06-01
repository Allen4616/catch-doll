package com.catchdoll.server.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catchdoll.server.entity.PointsGoods;
import com.catchdoll.server.mapper.PointsGoodsMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PointsGoodsService extends ServiceImpl<PointsGoodsMapper, PointsGoods> {

    /**
     * 获取可兑换的积分商品列表
     */
    public List<PointsGoods> getExchangeableList() {
        LocalDateTime now = LocalDateTime.now();
        return list(new LambdaQueryWrapper<PointsGoods>()
                .eq(PointsGoods::getStatus, 1)
                .gt(PointsGoods::getStock, 0)
                .le(PointsGoods::getStartTime, now)
                .ge(PointsGoods::getEndTime, now)
                .orderByAsc(PointsGoods::getPointsPrice));
    }

    /**
     * 分页查询
     */
    public Page<PointsGoods> getPage(Integer page, Integer size, Integer status) {
        Page<PointsGoods> pageParam = new Page<>(page, size);
        var wrapper = new LambdaQueryWrapper<PointsGoods>()
                .orderByDesc(PointsGoods::getCreateTime);
        if (status != null) {
            wrapper.eq(PointsGoods::getStatus, status);
        }
        return page(pageParam, wrapper);
    }

    /**
     * 扣除库存
     */
    @Transactional
    public boolean deductStock(Long id) {
        PointsGoods goods = getById(id);
        if (goods == null || goods.getStock() <= 0) {
            return false;
        }
        goods.setStock(goods.getStock() - 1);
        goods.setExchangeCount(goods.getExchangeCount() + 1);
        return updateById(goods);
    }

    /**
     * 恢复库存
     */
    @Transactional
    public boolean restoreStock(Long id) {
        PointsGoods goods = getById(id);
        if (goods == null) {
            return false;
        }
        goods.setStock(goods.getStock() + 1);
        goods.setExchangeCount(goods.getExchangeCount() - 1);
        return updateById(goods);
    }
}