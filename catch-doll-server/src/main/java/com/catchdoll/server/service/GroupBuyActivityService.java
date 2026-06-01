package com.catchdoll.server.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catchdoll.server.entity.GroupBuyActivity;
import com.catchdoll.server.mapper.GroupBuyActivityMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class GroupBuyActivityService extends com.baomidou.mybatisplus.extension.service.impl.ServiceImpl<GroupBuyActivityMapper, GroupBuyActivity> {

    /**
     * 获取进行中的拼团活动
     */
    public List<GroupBuyActivity> getActiveList() {
        LocalDateTime now = LocalDateTime.now();
        return list(new LambdaQueryWrapper<GroupBuyActivity>()
                .eq(GroupBuyActivity::getStatus, 1)
                .le(GroupBuyActivity::getStartTime, now)
                .ge(GroupBuyActivity::getEndTime, now)
                .orderByDesc(GroupBuyActivity::getStartTime));
    }

    /**
     * 获取商品关联的拼团活动
     */
    public GroupBuyActivity getByGoodsId(Long goodsId) {
        LocalDateTime now = LocalDateTime.now();
        return getOne(new LambdaQueryWrapper<GroupBuyActivity>()
                .eq(GroupBuyActivity::getGoodsId, goodsId)
                .eq(GroupBuyActivity::getStatus, 1)
                .le(GroupBuyActivity::getStartTime, now)
                .ge(GroupBuyActivity::getEndTime, now));
    }
}