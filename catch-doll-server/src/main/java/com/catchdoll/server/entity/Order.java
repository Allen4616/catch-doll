package com.catchdoll.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("`order`")
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("order_no")
    private String orderNo;

    @TableField("user_id")
    private Long userId;

    @TableField("buyer_user_type")
    private Integer buyerUserType;

    @TableField("shop_id")
    private Long shopId;

    @TableField("total_amount")
    private BigDecimal totalAmount;

    @TableField("discount_amount")
    private BigDecimal discountAmount;

    @TableField("pay_amount")
    private BigDecimal payAmount;

    private BigDecimal freight;

    @TableField("pay_type")
    private Integer payType;

    @TableField("pay_status")
    private Integer payStatus;

    @TableField("pay_voucher_url")
    private String payVoucherUrl;

    @TableField("pay_time")
    private LocalDateTime payTime;

    @TableField("pay_confirm_time")
    private LocalDateTime payConfirmTime;

    @TableField("pay_confirm_by")
    private Long payConfirmBy;

    @TableField("order_status")
    private Integer orderStatus;

    @TableField("archived")
    private Integer archived;

    @TableField("freight_status")
    private Integer freightStatus;

    @TableField("freight_confirm_time")
    private LocalDateTime freightConfirmTime;

    @TableField("freight_confirm_by")
    private Long freightConfirmBy;

    @TableField("enterprise_invoice_flag")
    private Integer enterpriseInvoiceFlag;

    @TableField("ship_company")
    private String shipCompany;

    @TableField("ship_no")
    private String shipNo;

    @TableField("ship_time")
    private LocalDateTime shipTime;

    @TableField("receiver_name")
    private String receiverName;

    @TableField("receiver_phone")
    private String receiverPhone;

    @TableField("receiver_address")
    private String receiverAddress;

    private String remark;

    @TableField("buyer_remark")
    private String buyerRemark;

    @TableField("merchant_remark")
    private String merchantRemark;

    @TableField("close_reason")
    private String closeReason;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
