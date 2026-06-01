package com.catchdoll.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String username;

    private String password;

    private String nickname;

    @TableField("real_name")
    private String realName;

    private String avatar;

    private String phone;

    private String email;

    /**
     * 用户类型: 1-买家 2-商家 3-管理员
     */
    private Integer userType;

    @TableField("user_category")
    private Integer userCategory;

    @TableField("company_name")
    private String companyName;

    @TableField("company_credit_code")
    private String companyCreditCode;

    @TableField("company_contact_name")
    private String companyContactName;

    @TableField("company_contact_phone")
    private String companyContactPhone;

    @TableField("company_bank_name")
    private String companyBankName;

    @TableField("company_bank_account")
    private String companyBankAccount;

    @TableField("company_cert_status")
    private Integer companyCertStatus;

    @TableField("member_level")
    private Integer memberLevel;

    @TableField("growth_value")
    private Integer growthValue;

    /**
     * 状态: 0-禁用 1-正常
     */
    private Integer status;

    @TableField("last_login_time")
    private LocalDateTime lastLoginTime;

    @TableField("last_login_ip")
    private String lastLoginIp;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
