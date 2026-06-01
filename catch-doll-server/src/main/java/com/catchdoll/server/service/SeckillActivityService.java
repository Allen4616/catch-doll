package com.catchdoll.server.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catchdoll.server.entity.SeckillActivity;
import com.catchdoll.server.mapper.SeckillActivityMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SeckillActivityService extends ServiceImpl<SeckillActivityMapper, SeckillActivity> {

    /**
     * 获取进行中的秒杀活动
     */
    public List<SeckillActivity> getActiveList() {
        LocalDateTime now = LocalDateTime.now();
        return list(new LambdaQueryWrapper<SeckillActivity>()
                .eq(SeckillActivity::getStatus, 1)
                .le(SeckillActivity::getStartTime, now)
                .ge(SeckillActivity::getEndTime, now)
                .orderByDesc(SeckillActivity::getStartTime));
    }

    /**
     * 获取商品详情关联的秒杀活动
     */
    public SeckillActivity getByGoodsId(Long goodsId) {
        LocalDateTime now = LocalDateTime.now();
        return getOne(new LambdaQueryWrapper<SeckillActivity>()
                .eq(SeckillActivity::getGoodsId, goodsId)
                .eq(SeckillActivity::getStatus, 1)
                .le(SeckillActivity::getStartTime, now)
                .ge(SeckillActivity::getEndTime, now));
    }

    /**
     * 扣减库存
     */
    @Transactional
    public boolean deductStock(Long id) {
        SeckillActivity activity = getById(id);
        if (activity == null || activity.getSoldCount() >= activity.getStock()) {
            return false;
        }
        activity.setSoldCount(activity.getSoldCount() + 1);
        return updateById(activity);
    }

    /**
     * 恢复库存
     */
    @Transactional
    public boolean restoreStock(Long id) {
        SeckillActivity activity = getById(id);
        if (activity == null || activity.getSoldCount() <= 0) {
            return false;
        }
        activity.setSoldCount(activity.getSoldCount() - 1);
        return updateById(activity);
    }

    /**
     * 更新活动状态
     */
    public void updateActivityStatus() {
        LocalDateTime now = LocalDateTime.now();
        // 即将开始
        list(new LambdaQueryWrapper<SeckillActivity>()
                .eq(SeckillActivity::getStatus, 0)
                .le(SeckillActivity::getStartTime, now))
                .forEach(a -> {
                    a.setStatus(1);
                    updateById(a);
                });
        // 已结束
        list(new LambdaQueryWrapper<SeckillActivity>()
                .eq(SeckillActivity::getStatus, 1)
                .lt(SeckillActivity::getEndTime, now))
                .forEach(a -> {
                    a.setStatus(2);
                    updateById(a);
                });
    }
}