package com.catchdoll.server.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catchdoll.server.entity.ShopInfo;
import com.catchdoll.server.mapper.ShopInfoMapper;
import org.springframework.stereotype.Service;

@Service
public class ShopInfoService extends ServiceImpl<ShopInfoMapper, ShopInfo> {
}