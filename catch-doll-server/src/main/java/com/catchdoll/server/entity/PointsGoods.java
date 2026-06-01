package com.catchdoll.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("points_goods")
public class PointsGoods {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("goods_name")
    private String goodsName;  // 商品名称

    @TableField("goods_desc")
    private String goodsDesc;  // 商品描述

    @TableField("cover_image")
    private String coverImage;  // 封面图

    @TableField("images")
    private String images;  // 图片集

    @TableField("points_price")
    private Integer pointsPrice;  // 积分价格

    @TableField("price")
    private BigDecimal price;  // 实际价格（用于参考）

    @TableField("stock")
    private Integer stock;  // 库存

    @TableField("exchange_count")
    private Integer exchangeCount;  // 已兑换数量

    @TableField("limit_per_user")
    private Integer limitPerUser;  // 每人限购

    @TableField("start_time")
    private LocalDateTime startTime;  // 上架开始时间

    @TableField("end_time")
    private LocalDateTime endTime;  // 上架结束时间

    @TableField("status")
    private Integer status;  // 状态: 0-待上架 1-上架 2-已下架

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}