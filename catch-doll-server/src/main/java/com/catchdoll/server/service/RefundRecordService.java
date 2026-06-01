package com.catchdoll.server.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catchdoll.server.entity.RefundRecord;
import com.catchdoll.server.mapper.RefundRecordMapper;
import org.springframework.stereotype.Service;

@Service
public class RefundRecordService extends ServiceImpl<RefundRecordMapper, RefundRecord> {
}