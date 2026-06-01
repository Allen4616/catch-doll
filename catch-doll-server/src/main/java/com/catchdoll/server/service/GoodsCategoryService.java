package com.catchdoll.server.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catchdoll.server.entity.GoodsCategory;
import com.catchdoll.server.mapper.GoodsCategoryMapper;
import org.springframework.stereotype.Service;

@Service
public class GoodsCategoryService extends ServiceImpl<GoodsCategoryMapper, GoodsCategory> {
}