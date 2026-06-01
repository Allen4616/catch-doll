package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.entity.UserMessage;
import com.catchdoll.server.service.AuthService;
import com.catchdoll.server.service.UserMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/message")
@RequiredArgsConstructor
public class MessageController {

    private final UserMessageService userMessageService;
    private final AuthService authService;

    @GetMapping("/list")
    public Result<Page<UserMessage>> list(
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) Integer messageType,
        @RequestParam(required = false) Integer isRead
    ) {
        Long userId = authService.currentUserId();
        Page<UserMessage> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<UserMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserMessage::getUserId, userId);
        if (messageType != null) {
            wrapper.eq(UserMessage::getMessageType, messageType);
        }
        if (isRead != null) {
            wrapper.eq(UserMessage::getIsRead, isRead);
        }
        wrapper.orderByDesc(UserMessage::getCreateTime);
        return Result.success(userMessageService.page(pageParam, wrapper));
    }

    @GetMapping("/detail/{id}")
    public Result<UserMessage> detail(@PathVariable Long id) {
        Long userId = authService.currentUserId();
        UserMessage message = userMessageService.getById(id);
        if (message != null && userId.equals(message.getUserId())) {
            userMessageService.update()
                .eq("id", id)
                .eq("is_read", 0)
                .set("is_read", 1)
                .update();
            message.setIsRead(1);
            return Result.success(message);
        }
        return Result.error(403, "无权查看该消息");
    }

    @PostMapping("/read/{id}")
    @Transactional
    public Result<?> read(@PathVariable Long id) {
        Long userId = authService.currentUserId();
        userMessageService.update()
            .eq("id", id)
            .eq("user_id", userId)
            .set("is_read", 1)
            .update();
        return Result.success();
    }

    @PostMapping("/readAll")
    public Result<?> readAll() {
        Long userId = authService.currentUserId();
        userMessageService.update()
            .set("is_read", 1)
            .eq("user_id", userId)
            .eq("is_read", 0)
            .update();
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        Long userId = authService.currentUserId();
        userMessageService.remove(new LambdaQueryWrapper<UserMessage>()
            .eq(UserMessage::getId, id)
            .eq(UserMessage::getUserId, userId));
        return Result.success();
    }
}
