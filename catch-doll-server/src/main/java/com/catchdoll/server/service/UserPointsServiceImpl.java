package com.catchdoll.server.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catchdoll.server.entity.UserPoints;
import com.catchdoll.server.entity.PointsRecord;
import com.catchdoll.server.mapper.UserPointsMapper;
import com.catchdoll.server.mapper.PointsRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserPointsServiceImpl extends ServiceImpl<UserPointsMapper, UserPoints> implements UserPointsService {

    private final PointsRecordMapper pointsRecordMapper;

    @Override
    public UserPoints getByUserId(Long userId) {
        return getOne(new LambdaQueryWrapper<UserPoints>().eq(UserPoints::getUserId, userId));
    }

    @Override
    @Transactional
    public void addPoints(Long userId, Integer points, Integer bizType, Long bizId, String remark) {
        // Use atomic SQL update to prevent race conditions
        boolean existed = update()
            .setSql("points = points + " + points)
            .setSql("total_points = total_points + " + points)
            .eq("user_id", userId)
            .update();

        // If no rows updated, user doesn't exist - create new
        if (!existed) {
            UserPoints userPoints = new UserPoints();
            userPoints.setUserId(userId);
            userPoints.setPoints(points);
            userPoints.setTotalPoints(points);
            save(userPoints);
        }

        // Record points change
        PointsRecord record = new PointsRecord();
        record.setUserId(userId);
        record.setPoints(points);
        record.setBizType(bizType);
        record.setBizId(bizId);
        record.setRemark(remark);
        pointsRecordMapper.insert(record);
    }

    @Override
    @Transactional
    public boolean deductPoints(Long userId, Integer points, Integer bizType, Long bizId, String remark) {
        // Atomic deduction with balance check in WHERE clause
        boolean success = update()
            .setSql("points = points - " + points)
            .eq("user_id", userId)
            .ge("points", points)  // Only deduct if sufficient balance
            .update();

        if (!success) {
            return false;
        }

        // Record points change (negative)
        PointsRecord record = new PointsRecord();
        record.setUserId(userId);
        record.setPoints(-points);
        record.setBizType(bizType);
        record.setBizId(bizId);
        record.setRemark(remark);
        pointsRecordMapper.insert(record);

        return true;
    }
}