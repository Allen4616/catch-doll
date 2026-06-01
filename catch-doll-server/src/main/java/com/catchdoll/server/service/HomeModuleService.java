package com.catchdoll.server.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catchdoll.server.entity.HomeModule;
import com.catchdoll.server.mapper.HomeModuleMapper;
import org.springframework.stereotype.Service;

@Service
public class HomeModuleService extends ServiceImpl<HomeModuleMapper, HomeModule> {
}
