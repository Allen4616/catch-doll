package com.catchdoll.server.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catchdoll.server.entity.WithdrawRecord;
import com.catchdoll.server.mapper.WithdrawRecordMapper;
import org.springframework.stereotype.Service;

@Service
public class WithdrawRecordService extends ServiceImpl<WithdrawRecordMapper, WithdrawRecord> {
}