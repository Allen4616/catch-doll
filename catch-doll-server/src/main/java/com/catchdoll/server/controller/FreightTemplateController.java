package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.entity.FreightTemplate;
import com.catchdoll.server.entity.FreightTemplateRule;
import com.catchdoll.server.service.AuthService;
import com.catchdoll.server.service.FreightTemplateRuleService;
import com.catchdoll.server.service.FreightTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/freight/template")
@RequiredArgsConstructor
public class FreightTemplateController {

    private final FreightTemplateService freightTemplateService;
    private final FreightTemplateRuleService freightTemplateRuleService;
    private final AuthService authService;

    @GetMapping("/list")
    public Result<Page<FreightTemplate>> list(
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) Long ownerId
    ) {
        Page<FreightTemplate> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<FreightTemplate> wrapper = new LambdaQueryWrapper<>();
        if (authService.isAdmin()) {
            if (ownerId != null) {
                wrapper.eq(FreightTemplate::getOwnerId, ownerId);
            }
        } else {
            authService.requireMerchantOrAdmin();
            wrapper.eq(FreightTemplate::getOwnerId, authService.currentUserId());
        }
        wrapper.orderByDesc(FreightTemplate::getCreateTime);
        return Result.success(freightTemplateService.page(pageParam, wrapper));
    }

    @GetMapping("/detail")
    public Result<FreightTemplate> detail(@RequestParam Long id) {
        FreightTemplate template = freightTemplateService.getById(id);
        if (template == null) {
            return Result.error("模板不存在");
        }
        if (!authService.isAdmin()) {
            authService.requireMerchantOrAdmin();
            if (!template.getOwnerId().equals(authService.currentUserId())) {
                return Result.error("无权访问该模板");
            }
        }
        return Result.success(template);
    }

    @GetMapping("/rules")
    public Result<List<FreightTemplateRule>> rules(@RequestParam Long templateId) {
        return Result.success(freightTemplateRuleService.list(
            new LambdaQueryWrapper<FreightTemplateRule>()
                .eq(FreightTemplateRule::getTemplateId, templateId)
                .orderByAsc(FreightTemplateRule::getSort)
        ));
    }

    @PostMapping("/create")
    public Result<?> create(@RequestBody FreightTemplate template) {
        authService.requireMerchantOrAdmin();
        if (!authService.isAdmin()) {
            template.setOwnerId(authService.currentUserId());
            template.setOwnerType(2);
        }
        freightTemplateService.save(template);
        return Result.success(template);
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody FreightTemplate template) {
        authService.requireMerchantOrAdmin();
        FreightTemplate existing = freightTemplateService.getById(template.getId());
        if (existing == null) {
            return Result.error("模板不存在");
        }
        if (!authService.isAdmin() && !existing.getOwnerId().equals(authService.currentUserId())) {
            return Result.error("无权操作该模板");
        }
        template.setOwnerId(existing.getOwnerId());
        template.setOwnerType(existing.getOwnerType());
        freightTemplateService.updateById(template);
        return Result.success();
    }

    @DeleteMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        authService.requireMerchantOrAdmin();
        FreightTemplate existing = freightTemplateService.getById(id);
        if (existing == null) {
            return Result.error("模板不存在");
        }
        if (!authService.isAdmin() && !existing.getOwnerId().equals(authService.currentUserId())) {
            return Result.error("无权操作该模板");
        }
        freightTemplateService.removeById(id);
        freightTemplateRuleService.remove(
            new LambdaQueryWrapper<FreightTemplateRule>().eq(FreightTemplateRule::getTemplateId, id)
        );
        return Result.success();
    }

    @PostMapping("/rule/save")
    public Result<?> saveRule(@RequestBody FreightTemplateRule rule) {
        authService.requireMerchantOrAdmin();
        FreightTemplate template = freightTemplateService.getById(rule.getTemplateId());
        if (template == null) {
            return Result.error("模板不存在");
        }
        if (!authService.isAdmin() && !template.getOwnerId().equals(authService.currentUserId())) {
            return Result.error("无权操作该模板");
        }
        freightTemplateRuleService.saveOrUpdate(rule);
        return Result.success();
    }

    @DeleteMapping("/rule/delete")
    public Result<?> deleteRule(@RequestParam Long id) {
        authService.requireMerchantOrAdmin();
        FreightTemplateRule rule = freightTemplateRuleService.getById(id);
        if (rule == null) {
            return Result.error("规则不存在");
        }
        FreightTemplate template = freightTemplateService.getById(rule.getTemplateId());
        if (template == null) {
            return Result.error("模板不存在");
        }
        if (!authService.isAdmin() && !template.getOwnerId().equals(authService.currentUserId())) {
            return Result.error("无权操作该模板");
        }
        freightTemplateRuleService.removeById(id);
        return Result.success();
    }
}
