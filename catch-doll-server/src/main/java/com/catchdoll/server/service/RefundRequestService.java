package com.catchdoll.server.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catchdoll.server.entity.RefundRequest;
import com.catchdoll.server.mapper.RefundRequestMapper;
import org.springframework.stereotype.Service;

@Service
public class RefundRequestService extends ServiceImpl<RefundRequestMapper, RefundRequest> {
}