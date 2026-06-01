package com.catchdoll.server.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catchdoll.server.entity.InspectionTask;
import com.catchdoll.server.mapper.InspectionTaskMapper;
import org.springframework.stereotype.Service;

@Service
public class InspectionTaskService extends ServiceImpl<InspectionTaskMapper, InspectionTask> {
}
