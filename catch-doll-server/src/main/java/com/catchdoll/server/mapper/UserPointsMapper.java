package com.catchdoll.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.catchdoll.server.entity.UserPoints;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserPointsMapper extends BaseMapper<UserPoints> {
}