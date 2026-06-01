package com.catchdoll.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.catchdoll.server.entity.UserMessage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMessageMapper extends BaseMapper<UserMessage> {
}