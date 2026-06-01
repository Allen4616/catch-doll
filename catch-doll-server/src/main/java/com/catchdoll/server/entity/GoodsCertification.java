package com.catchdoll.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("goods_certification")
public class GoodsCertification implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("goods_id")
    private Long goodsId;

    @TableField("apply_id")
    private Long applyId;

    @TableField("report_id")
    private Long reportId;

    @TableField("certification_type")
    private Integer certificationType;

    @TableField("certification_label")
    private String certificationLabel;

    private Integer status;

    @TableField("valid_start_time")
    private LocalDateTime validStartTime;

    @TableField("valid_end_time")
    private LocalDateTime validEndTime;

    @TableField("issued_by")
    private Long issuedBy;

    @TableField("issued_time")
    private LocalDateTime issuedTime;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
