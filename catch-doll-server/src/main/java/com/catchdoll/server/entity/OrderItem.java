package com.catchdoll.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("order_item")
public class OrderItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("order_id")
    private Long orderId;

    @TableField("goods_id")
    private Long goodsId;

    @TableField("sku_id")
    private Long skuId;

    @TableField("goods_name")
    private String goodsName;

    @TableField("sku_name")
    private String skuName;

    @TableField("sku_spec")
    private String skuSpec;

    private String unit;

    @TableField("goods_type")
    private Integer goodsType;

    @TableField("certification_label_snapshot")
    private String certificationLabelSnapshot;

    @TableField("inspection_video_snapshot")
    private String inspectionVideoSnapshot;

    @TableField("ladder_rule_snapshot")
    private String ladderRuleSnapshot;

    @TableField("freight_rule_snapshot")
    private String freightRuleSnapshot;

    @TableField("cover_image")
    private String goodsImage;

    private BigDecimal price;

    private Integer quantity;

    @TableField("total_price")
    private BigDecimal totalPrice;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
