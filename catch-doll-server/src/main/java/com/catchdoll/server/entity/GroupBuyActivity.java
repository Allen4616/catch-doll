package com.catchdoll.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("group_buy_activity")
public class GroupBuyActivity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("activity_name")
    private String activityName;  // 活动名称

    @TableField("goods_id")
    private Long goodsId;  // 商品ID

    @TableField("group_price")
    private BigDecimal groupPrice;  // 拼团价

    @TableField("original_price")
    private BigDecimal originalPrice;  // 原价

    @TableField("required_count")
    private Integer requiredCount;  // 成团人数

    @TableField("limit_per_user")
    private Integer limitPerUser;  // 限购

    @TableField("expire_hours")
    private Integer expireHours;  // 拼团有效时长（小时）

    @TableField("start_time")
    private LocalDateTime startTime;  // 开始时间

    @TableField("end_time")
    private LocalDateTime endTime;  // 结束时间

    @TableField("status")
    private Integer status;  // 状态: 0-未开始 1-进行中 2-已结束

    @TableField("description")
    private String description;  // 拼团说明

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}