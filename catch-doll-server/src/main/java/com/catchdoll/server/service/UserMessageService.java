package com.catchdoll.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.catchdoll.server.entity.UserMessage;

public interface UserMessageService extends IService<UserMessage> {

    /**
     * 发送消息
     */
    void sendMessage(Long userId, String title, String content, Integer messageType, Integer linkType, Long linkId);
}