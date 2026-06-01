package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.dto.inspection.InspectionReportCreateRequest;
import com.catchdoll.server.entity.CertificationApply;
import com.catchdoll.server.entity.Goods;
import com.catchdoll.server.entity.InspectionReport;
import com.catchdoll.server.entity.InspectionTask;
import com.catchdoll.server.enums.InspectionTaskStatus;
import com.catchdoll.server.service.AuthService;
import com.catchdoll.server.service.CertificationApplyService;
import com.catchdoll.server.service.GoodsService;
import com.catchdoll.server.service.InspectionReportService;
import com.catchdoll.server.service.InspectionTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/inspection")
@RequiredArgsConstructor
public class InspectionController {

    private final InspectionTaskService inspectionTaskService;
    private final InspectionReportService inspectionReportService;
    private final CertificationApplyService certificationApplyService;
    private final GoodsService goodsService;
    private final AuthService authService;

    @GetMapping("/task/list")
    public Result<Page<InspectionTask>> taskList(
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) Integer taskStatus
    ) {
        authService.requireInspectorOrAdmin();
        Page<InspectionTask> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<InspectionTask> wrapper = new LambdaQueryWrapper<>();
        if (!authService.isAdmin()) {
            wrapper.eq(InspectionTask::getInspectorId, authService.currentUserId());
        }
        if (taskStatus != null) {
            wrapper.eq(InspectionTask::getTaskStatus, taskStatus);
        }
        wrapper.orderByDesc(InspectionTask::getCreateTime);
        return Result.success(inspectionTaskService.page(pageParam, wrapper));
    }

    @GetMapping("/task/detail")
    public Result<InspectionTask> taskDetail(@RequestParam Long id) {
        authService.requireInspectorOrAdmin();
        InspectionTask task = inspectionTaskService.getById(id);
        if (task == null) {
            return Result.error("任务不存在");
        }
        if (!authService.isAdmin() && !authService.currentUserId().equals(task.getInspectorId())) {
            return Result.error("无权访问该任务");
        }
        return Result.success(task);
    }

    @PutMapping("/task/accept")
    public Result<?> accept(@RequestParam Long id) {
        authService.requireInspectorOrAdmin();
        InspectionTask task = inspectionTaskService.getById(id);
        if (task == null) {
            return Result.error("任务不存在");
        }
        if (!authService.isAdmin() && !authService.currentUserId().equals(task.getInspectorId())) {
            return Result.error("无权接单");
        }
        task.setTaskStatus(InspectionTaskStatus.ACCEPTED.getCode());
        task.setAcceptTime(LocalDateTime.now());
        inspectionTaskService.updateById(task);
        return Result.success();
    }

    @PutMapping("/task/schedule")
    public Result<?> schedule(@RequestParam Long id, @RequestParam String planTime) {
        authService.requireInspectorOrAdmin();
        InspectionTask task = inspectionTaskService.getById(id);
        if (task == null) {
            return Result.error("任务不存在");
        }
        if (!authService.isAdmin() && !authService.currentUserId().equals(task.getInspectorId())) {
            return Result.error("无权操作");
        }
        task.setTaskStatus(InspectionTaskStatus.SCHEDULED.getCode());
        task.setPlanTime(LocalDateTime.parse(planTime));
        inspectionTaskService.updateById(task);
        return Result.success();
    }

    @PutMapping("/task/start")
    public Result<?> start(@RequestParam Long id) {
        authService.requireInspectorOrAdmin();
        InspectionTask task = inspectionTaskService.getById(id);
        if (task == null) {
            return Result.error("任务不存在");
        }
        if (!authService.isAdmin() && !authService.currentUserId().equals(task.getInspectorId())) {
            return Result.error("无权操作");
        }
        if (!InspectionTaskStatus.ACCEPTED.getCode().equals(task.getTaskStatus())
            && !InspectionTaskStatus.SCHEDULED.getCode().equals(task.getTaskStatus())) {
            return Result.error("当前任务状态无法开始验机");
        }
        task.setTaskStatus(InspectionTaskStatus.INSPECTING.getCode());
        task.setStartTime(LocalDateTime.now());
        inspectionTaskService.updateById(task);
        return Result.success();
    }

    @PostMapping("/report/create")
    public Result<?> createReport(@RequestBody InspectionReportCreateRequest request) {
        authService.requireInspectorOrAdmin();
        InspectionTask task = inspectionTaskService.getById(request.getTaskId());
        if (task == null) {
            return Result.error("任务不存在");
        }
        if (!authService.isAdmin() && !authService.currentUserId().equals(task.getInspectorId())) {
            return Result.error("无权操作");
        }
        if (!InspectionTaskStatus.INSPECTING.getCode().equals(task.getTaskStatus())
            && !InspectionTaskStatus.SCHEDULED.getCode().equals(task.getTaskStatus())) {
            return Result.error("当前任务状态无法提交报告");
        }
        task.setTaskStatus(InspectionTaskStatus.FINISHED.getCode());
        task.setFinishTime(LocalDateTime.now());
        inspectionTaskService.updateById(task);

        InspectionReport report = new InspectionReport();
        report.setTaskId(task.getId());
        report.setApplyId(task.getApplyId());
        report.setGoodsId(task.getGoodsId());
        report.setInspectorId(task.getInspectorId());
        report.setReportNo("IR" + System.currentTimeMillis());
        report.setReportContent(request.getReportContent());
        report.setReportImages(request.getReportImages());
        report.setReportVideoUrl(request.getReportVideoUrl());
        report.setInspectionResult(request.getInspectionResult());
        report.setSuggestion(request.getSuggestion());
        report.setSubmitTime(LocalDateTime.now());
        report.setAuditStatus(0);
        inspectionReportService.save(report);

        CertificationApply apply = certificationApplyService.getById(task.getApplyId());
        if (apply != null) {
            apply.setStatus(2);
            certificationApplyService.updateById(apply);
        }
        Goods goods = goodsService.getById(task.getGoodsId());
        if (goods != null) {
            goods.setCertificationStatus(3);
            goodsService.updateById(goods);
        }
        return Result.success(report);
    }
}
