package com.catchdoll.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("refund_record")
public class RefundRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("refund_id")
    private Long refundId;

    @TableField("order_id")
    private Long orderId;

    /**
     * 操作人类型: 1-用户 2-商家 3-平台
     */
    @TableField("operator_type")
    private Integer operatorType;

    @TableField("operator_id")
    private Long operatorId;

    /**
     * 操作: 1-申请 2-同意 3-拒绝 4-撤消 5-仲裁
     */
    private Integer action;

    private String remark;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}