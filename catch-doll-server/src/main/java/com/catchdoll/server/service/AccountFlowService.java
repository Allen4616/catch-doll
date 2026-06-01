package com.catchdoll.server.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catchdoll.server.entity.AccountFlow;
import com.catchdoll.server.mapper.AccountFlowMapper;
import org.springframework.stereotype.Service;

@Service
public class AccountFlowService extends ServiceImpl<AccountFlowMapper, AccountFlow> {
}