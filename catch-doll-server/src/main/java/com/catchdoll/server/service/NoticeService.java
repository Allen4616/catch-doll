package com.catchdoll.server.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catchdoll.server.entity.Notice;
import com.catchdoll.server.mapper.NoticeMapper;
import org.springframework.stereotype.Service;

@Service
public class NoticeService extends ServiceImpl<NoticeMapper, Notice> {
}