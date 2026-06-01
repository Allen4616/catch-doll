package com.catchdoll.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("account_flow")
public class AccountFlow implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("shop_id")
    private Long shopId;

    /**
     * 流水类型: 1-收入 2-支出(提现)
     */
    @TableField("flow_type")
    private Integer flowType;

    /**
     * 业务类型: 1-订单收入 2-退款 3-提现 4-服务费
     */
    @TableField("biz_type")
    private Integer bizType;

    /**
     * 关联订单ID
     */
    @TableField("order_id")
    private Long orderId;

    /**
     * 关联提现ID
     */
    @TableField("withdraw_id")
    private Long withdrawId;

    /**
     * 金额
     */
    @TableField("amount")
    private BigDecimal amount;

    /**
     * 流水说明
     */
    private String remark;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}