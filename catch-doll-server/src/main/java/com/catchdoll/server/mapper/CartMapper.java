package com.catchdoll.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.catchdoll.server.entity.Cart;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CartMapper extends BaseMapper<Cart> {
}