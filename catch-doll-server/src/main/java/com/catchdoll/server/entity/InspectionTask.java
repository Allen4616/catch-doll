package com.catchdoll.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("inspection_task")
public class InspectionTask implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("apply_id")
    private Long applyId;

    @TableField("goods_id")
    private Long goodsId;

    @TableField("shop_id")
    private Long shopId;

    @TableField("inspector_id")
    private Long inspectorId;

    @TableField("task_status")
    private Integer taskStatus;

    @TableField("plan_time")
    private LocalDateTime planTime;

    @TableField("accept_time")
    private LocalDateTime acceptTime;

    @TableField("start_time")
    private LocalDateTime startTime;

    @TableField("finish_time")
    private LocalDateTime finishTime;

    @TableField("contact_name")
    private String contactName;

    @TableField("contact_phone")
    private String contactPhone;

    private String address;

    private String remark;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
