package com.catchdoll.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("inspection_report")
public class InspectionReport implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("task_id")
    private Long taskId;

    @TableField("apply_id")
    private Long applyId;

    @TableField("goods_id")
    private Long goodsId;

    @TableField("inspector_id")
    private Long inspectorId;

    @TableField("report_no")
    private String reportNo;

    @TableField("report_content")
    private String reportContent;

    @TableField("report_images")
    private String reportImages;

    @TableField("report_video_url")
    private String reportVideoUrl;

    @TableField("inspection_result")
    private Integer inspectionResult;

    private String suggestion;

    @TableField("submit_time")
    private LocalDateTime submitTime;

    @TableField("audit_status")
    private Integer auditStatus;

    @TableField("audit_by")
    private Long auditBy;

    @TableField("audit_time")
    private LocalDateTime auditTime;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
