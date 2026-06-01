package com.catchdoll.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("merchant_account")
public class MerchantAccount implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("shop_id")
    private Long shopId;

    /**
     * 账户余额
     */
    @TableField("balance")
    private BigDecimal balance;

    /**
     * 冻结金额（提现中）
     */
    @TableField("frozen_amount")
    private BigDecimal frozenAmount;

    /**
     * 累计收入
     */
    @TableField("total_income")
    private BigDecimal totalIncome;

    /**
     * 累计提现
     */
    @TableField("total_withdraw")
    private BigDecimal totalWithdraw;

    /**
     * 状态: 0-正常 1-冻结
     */
    private Integer status;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}