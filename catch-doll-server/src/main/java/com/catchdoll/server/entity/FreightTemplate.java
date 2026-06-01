package com.catchdoll.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("freight_template")
public class FreightTemplate implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("template_name")
    private String templateName;

    @TableField("owner_type")
    private Integer ownerType;

    @TableField("owner_id")
    private Long ownerId;

    @TableField("charge_mode")
    private Integer chargeMode;

    @TableField("template_scope")
    private Integer templateScope;

    private Integer status;

    @TableField("audit_status")
    private Integer auditStatus;

    private String remark;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
