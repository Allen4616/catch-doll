package com.catchdoll.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("certification_apply")
public class CertificationApply implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("apply_no")
    private String applyNo;

    @TableField("goods_id")
    private Long goodsId;

    @TableField("shop_id")
    private Long shopId;

    @TableField("apply_user_id")
    private Long applyUserId;

    @TableField("certification_type")
    private Integer certificationType;

    @TableField("inspection_video_url")
    private String inspectionVideoUrl;

    @TableField("inspection_requirements")
    private String inspectionRequirements;

    private Integer status;

    @TableField("appoint_time")
    private LocalDateTime appointTime;

    @TableField("audit_by")
    private Long auditBy;

    @TableField("audit_time")
    private LocalDateTime auditTime;

    @TableField("audit_remark")
    private String auditRemark;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
