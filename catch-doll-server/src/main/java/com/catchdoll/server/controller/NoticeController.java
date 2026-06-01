package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.entity.Notice;
import com.catchdoll.server.service.AuthService;
import com.catchdoll.server.service.NoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notice")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;
    private final AuthService authService;

    @GetMapping("/list")
    public Result<List<Notice>> list() {
        List<Notice> list = noticeService.list(
            new LambdaQueryWrapper<Notice>()
                .eq(Notice::getStatus, 1)
                .orderByDesc(Notice::getCreateTime)
        );
        return Result.success(list);
    }

    @GetMapping("/detail")
    public Result<Notice> detail(@RequestParam Long id) {
        return Result.success(noticeService.getById(id));
    }

    @PostMapping("/add")
    public Result<?> add(@RequestBody Notice notice) {
        authService.requireAdmin();
        noticeService.save(notice);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody Notice notice) {
        authService.requireAdmin();
        noticeService.updateById(notice);
        return Result.success();
    }

    @DeleteMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        authService.requireAdmin();
        noticeService.removeById(id);
        return Result.success();
    }
}
