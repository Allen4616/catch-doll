package com.catchdoll.server.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catchdoll.server.entity.GoodsComment;
import com.catchdoll.server.mapper.GoodsCommentMapper;
import org.springframework.stereotype.Service;

@Service
public class GoodsCommentService extends ServiceImpl<GoodsCommentMapper, GoodsComment> {
}
