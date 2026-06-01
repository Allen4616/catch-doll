package com.catchdoll.server.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catchdoll.server.entity.OrderStatusLog;
import com.catchdoll.server.mapper.OrderStatusLogMapper;
import org.springframework.stereotype.Service;

@Service
public class OrderStatusLogService extends ServiceImpl<OrderStatusLogMapper, OrderStatusLog> {
}