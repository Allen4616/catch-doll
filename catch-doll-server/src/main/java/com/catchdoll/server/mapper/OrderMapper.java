package com.catchdoll.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.catchdoll.server.entity.Order;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}