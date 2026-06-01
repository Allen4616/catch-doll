package com.catchdoll.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("seckill_activity")
public class SeckillActivity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("activity_name")
    private String activityName;  // 活动名称

    @TableField("goods_id")
    private Long goodsId;  // 商品ID

    @TableField("seckill_price")
    private BigDecimal seckillPrice;  // 秒杀价

    @TableField("original_price")
    private BigDecimal originalPrice;  // 原价

    @TableField("stock")
    private Integer stock;  // 秒杀库存

    @TableField("sold_count")
    private Integer soldCount;  // 已售数量

    @TableField("limit_per_user")
    private Integer limitPerUser;  // 每人限购数量

    @TableField("start_time")
    private LocalDateTime startTime;  // 开始时间

    @TableField("end_time")
    private LocalDateTime endTime;  // 结束时间

    @TableField("status")
    private Integer status;  // 状态: 0-未开始 1-进行中 2-已结束 3-已暂停

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}