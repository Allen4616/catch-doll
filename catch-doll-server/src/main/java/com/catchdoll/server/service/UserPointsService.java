package com.catchdoll.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.catchdoll.server.entity.UserPoints;
import com.catchdoll.server.entity.PointsRecord;

public interface UserPointsService extends IService<UserPoints> {

    /**
     * 获取用户积分
     */
    UserPoints getByUserId(Long userId);

    /**
     * 增加积分
     */
    void addPoints(Long userId, Integer points, Integer bizType, Long bizId, String remark);

    /**
     * 扣除积分
     */
    boolean deductPoints(Long userId, Integer points, Integer bizType, Long bizId, String remark);
}