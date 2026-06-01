package com.catchdoll.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("refund_request")
public class RefundRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("order_id")
    private Long orderId;

    @TableField("order_no")
    private String orderNo;

    @TableField("user_id")
    private Long userId;

    @TableField("shop_id")
    private Long shopId;

    /**
     * 售后类型: 1-退货退款 2-仅退款 3-换货
     */
    @TableField("refund_type")
    private Integer refundType;

    /**
     * 退款原因
     */
    @TableField("refund_reason")
    private String refundReason;

    /**
     * 退款说明
     */
    @TableField("refund_desc")
    private String refundDesc;

    /**
     * 退款金额
     */
    @TableField("refund_amount")
    private BigDecimal refundAmount;

    /**
     * 图片凭证
     */
    @TableField("images")
    private String images;

    /**
     * 状态: 0-待处理 1-商家同意 2-商家拒绝 3-用户撤消 4-平台仲裁中 5-已退款 6-已拒绝
     */
    private Integer status;

    /**
     * 处理备注
     */
    @TableField("handle_remark")
    private String handleRemark;

    @TableField("handle_time")
    private LocalDateTime handleTime;

    @TableField("admin_id")
    private Long adminId;

    @TableField("admin_remark")
    private String adminRemark;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}