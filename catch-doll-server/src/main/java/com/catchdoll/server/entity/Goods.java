package com.catchdoll.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("goods")
public class Goods implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("shop_id")
    private Long shopId;

    @TableField("category_id")
    private Long categoryId;

    @TableField("goods_name")
    private String goodsName;

    @TableField("goods_desc")
    private String goodsDesc;

    /**
     * 商品类型: 1-新机整机 2-配件 3-二手设备
     */
    @TableField("goods_type")
    private Integer goodsType;

    @TableField("goods_sub_type")
    private String goodsSubType;

    private BigDecimal price;

    @TableField("original_price")
    private BigDecimal originalPrice;

    private Integer stock;

    private String unit;

    private String images;

    @TableField("detail_images")
    private String detailImages;

    private String specs;

    /**
     * 状态: 0-待审核 1-上架 2-下架 3-审核拒绝
     */
    private Integer status;

    @TableField("audit_remark")
    private String auditRemark;

    private Integer sales;

    @TableField("view_count")
    private Integer viewCount;

    // 二手设备特殊字段
    @TableField("condition_grade")
    private String conditionGrade;  // 成色等级: 99新 95新 9成新 8成新 7成新

    @TableField("usage_hours")
    private Integer usageHours;  // 使用时长(小时)

    @TableField("production_year")
    private Integer productionYear;  // 生产年份

    @TableField("warranty_days")
    private Integer warrantyDays;  // 质保天数

    @TableField("warranty_note")
    private String warrantyNote;  // 质保说明

    @TableField("repair_history")
    private String repairHistory;  // 维修记录

    @TableField("support_public_transfer")
    private Integer supportPublicTransfer;

    @TableField("freight_type")
    private Integer freightType;

    @TableField("fixed_freight_amount")
    private BigDecimal fixedFreightAmount;

    @TableField("freight_template_id")
    private Long freightTemplateId;

    @TableField("support_self_pickup")
    private Integer supportSelfPickup;

    @TableField("ladder_pricing_enabled")
    private Integer ladderPricingEnabled;

    @TableField("compatibility_desc")
    private String compatibilityDesc;

    @TableField("inspection_video_url")
    private String inspectionVideoUrl;

    @TableField("inspection_video_cover")
    private String inspectionVideoCover;

    @TableField("inspection_required")
    private Integer inspectionRequired;

    @TableField("certification_status")
    private Integer certificationStatus;

    @TableField("certification_label")
    private String certificationLabel;

    @TableField("certification_id")
    private Long certificationId;

    @TableField("quality_tag_json")
    private String qualityTagJson;

    // ============ 新增规格字段 ============
    // 基本信息
    @TableField("brand")
    private String brand;  // 品牌

    @TableField("model")
    private String model;  // 型号

    @TableField("origin_place")
    private String originPlace;  // 产地

    // 硬件配置
    @TableField("has_lights")
    private Integer hasLights;  // 灯光系统（0否/1是）

    @TableField("control_system")
    private Integer controlSystem;  // 控制系统（0无/1有）

    @TableField("decor_panel")
    private String decorPanel;  // 装饰面板（亚克力/吸塑）

    @TableField("body_material")
    private String bodyMaterial;  // 机身材质

    @TableField("screen_type")
    private String screenType;  // 屏幕类型

    @TableField("claw_adjust")
    private Integer clawAdjust;  // 爪力调节（0不可/1可）

    // 销售信息
    @TableField("pay_type")
    private String payType;  // 支付方式（投币/扫码）

    // 适用信息
    @TableField("age_range")
    private String ageRange;  // 适用年龄段

    @TableField("device_type")
    private String deviceType;  // 设备种类

    @TableField("theme_style")
    private String themeStyle;  // 主题风格

    @TableField("applicable_gender")
    private String applicableGender;  // 适用性别

    // 位置信息
    @TableField("province")
    private String province;  // 省份

    @TableField("city")
    private String city;  // 城市

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
