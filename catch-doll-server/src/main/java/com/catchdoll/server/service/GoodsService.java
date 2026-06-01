package com.catchdoll.server.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catchdoll.server.entity.Goods;
import com.catchdoll.server.mapper.GoodsMapper;
import org.springframework.stereotype.Service;

@Service
public class GoodsService extends ServiceImpl<GoodsMapper, Goods> {
}