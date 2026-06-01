package com.catchdoll.server.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catchdoll.server.entity.PublicTransferRecord;
import com.catchdoll.server.mapper.PublicTransferRecordMapper;
import org.springframework.stereotype.Service;

@Service
public class PublicTransferRecordService extends ServiceImpl<PublicTransferRecordMapper, PublicTransferRecord> {
}
