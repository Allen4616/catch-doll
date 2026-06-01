package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.dto.cert.CertificationApplyCreateRequest;
import com.catchdoll.server.dto.cert.CertificationAssignRequest;
import com.catchdoll.server.dto.cert.CertificationAuditRequest;
import com.catchdoll.server.entity.*;
import com.catchdoll.server.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/cert")
@RequiredArgsConstructor
public class CertificationController {

    private final CertificationApplyService certificationApplyService;
    private final InspectionTaskService inspectionTaskService;
    private final InspectionReportService inspectionReportService;
    private final GoodsCertificationService goodsCertificationService;
    private final GoodsService goodsService;
    private final AuthService authService;

    @GetMapping("/apply/list")
    public Result<Page<CertificationApply>> list(
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) Integer status
    ) {
        Page<CertificationApply> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<CertificationApply> wrapper = new LambdaQueryWrapper<>();
        if (!authService.isAdmin()) {
            authService.requireMerchantOrAdmin();
            wrapper.eq(CertificationApply::getApplyUserId, authService.currentUserId());
        }
        if (status != null) {
            wrapper.eq(CertificationApply::getStatus, status);
        }
        wrapper.orderByDesc(CertificationApply::getCreateTime);
        return Result.success(certificationApplyService.page(pageParam, wrapper));
    }

    @GetMapping("/apply/detail")
    public Result<CertificationApply> detail(@RequestParam Long id) {
        CertificationApply apply = certificationApplyService.getById(id);
        if (apply == null) {
            return Result.error("认证申请不存在");
        }
        if (!authService.isAdmin() && !apply.getApplyUserId().equals(authService.currentUserId())) {
            return Result.error("无权访问该认证申请");
        }
        return Result.success(apply);
    }

    @PostMapping("/apply/create")
    public Result<?> create(@RequestBody CertificationApplyCreateRequest request) {
        authService.requireMerchantOrAdmin();
        Goods goods = goodsService.getById(request.getGoodsId());
        authService.assertGoodsAccess(goods);
        CertificationApply apply = new CertificationApply();
        apply.setApplyNo("CA" + System.currentTimeMillis());
        apply.setGoodsId(goods.getId());
        apply.setShopId(goods.getShopId());
        apply.setApplyUserId(authService.currentUserId());
        apply.setCertificationType(request.getCertificationType());
        apply.setInspectionVideoUrl(request.getInspectionVideoUrl());
        apply.setInspectionRequirements(request.getInspectionRequirements());
        apply.setStatus(0);
        certificationApplyService.save(apply);

        goods.setCertificationStatus(1);
        goods.setInspectionRequired(1);
        if (request.getInspectionVideoUrl() != null) {
            goods.setInspectionVideoUrl(request.getInspectionVideoUrl());
        }
        goodsService.updateById(goods);
        return Result.success(apply);
    }

    @PutMapping("/apply/assign")
    public Result<?> assign(@RequestParam Long id, @RequestBody CertificationAssignRequest request) {
        authService.requireAdmin();
        CertificationApply apply = certificationApplyService.getById(id);
        if (apply == null) {
            return Result.error("认证申请不存在");
        }
        apply.setStatus(1);
        apply.setAppointTime(request.getAppointTime());
        certificationApplyService.updateById(apply);

        InspectionTask task = inspectionTaskService.getOne(
            new LambdaQueryWrapper<InspectionTask>().eq(InspectionTask::getApplyId, apply.getId())
        );
        if (task == null) {
            task = new InspectionTask();
            task.setApplyId(apply.getId());
            task.setGoodsId(apply.getGoodsId());
            task.setShopId(apply.getShopId());
        }
        task.setInspectorId(request.getInspectorId());
        task.setPlanTime(request.getAppointTime());
        task.setRemark(request.getRemark());
        task.setTaskStatus(0);
        inspectionTaskService.saveOrUpdate(task);

        Goods goods = goodsService.getById(apply.getGoodsId());
        if (goods != null) {
            goods.setCertificationStatus(2);
            goodsService.updateById(goods);
        }
        return Result.success(task);
    }

    @PutMapping("/apply/audit")
    public Result<?> audit(@RequestParam Long id, @RequestBody CertificationAuditRequest request) {
        authService.requireAdmin();
        CertificationApply apply = certificationApplyService.getById(id);
        if (apply == null) {
            return Result.error("认证申请不存在");
        }
        Goods goods = goodsService.getById(apply.getGoodsId());
        apply.setAuditBy(authService.currentUserId());
        apply.setAuditTime(LocalDateTime.now());
        apply.setAuditRemark(request.getRemark());
        if (Boolean.TRUE.equals(request.getApproved())) {
            apply.setStatus(3);
            certificationApplyService.updateById(apply);
            GoodsCertification certification = new GoodsCertification();
            certification.setGoodsId(apply.getGoodsId());
            certification.setApplyId(apply.getId());
            InspectionReport report = inspectionReportService.getOne(
                new LambdaQueryWrapper<InspectionReport>().eq(InspectionReport::getApplyId, apply.getId())
                    .orderByDesc(InspectionReport::getCreateTime).last("LIMIT 1")
            );
            if (report != null) {
                certification.setReportId(report.getId());
            }
            certification.setCertificationType(apply.getCertificationType());
            certification.setCertificationLabel(request.getCertificationLabel() == null ? "平台已验" : request.getCertificationLabel());
            certification.setStatus(1);
            certification.setIssuedBy(authService.currentUserId());
            certification.setIssuedTime(LocalDateTime.now());
            goodsCertificationService.save(certification);
            if (goods != null) {
                goods.setCertificationId(certification.getId());
                goods.setCertificationStatus(4);
                goods.setCertificationLabel(certification.getCertificationLabel());
                goodsService.updateById(goods);
            }
            return Result.success(certification);
        }

        apply.setStatus(4);
        certificationApplyService.updateById(apply);
        if (goods != null) {
            goods.setCertificationStatus(5);
            goodsService.updateById(goods);
        }
        return Result.success();
    }

    @GetMapping("/report/detail")
    public Result<InspectionReport> reportDetail(@RequestParam Long applyId) {
        InspectionReport report = inspectionReportService.getOne(
            new LambdaQueryWrapper<InspectionReport>()
                .eq(InspectionReport::getApplyId, applyId)
                .orderByDesc(InspectionReport::getCreateTime)
                .last("LIMIT 1")
        );
        if (report == null) {
            return Result.error("验机报告不存在");
        }
        return Result.success(report);
    }
}
