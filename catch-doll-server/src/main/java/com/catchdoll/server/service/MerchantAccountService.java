package com.catchdoll.server.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catchdoll.server.entity.MerchantAccount;
import com.catchdoll.server.mapper.MerchantAccountMapper;
import org.springframework.stereotype.Service;

@Service
public class MerchantAccountService extends ServiceImpl<MerchantAccountMapper, MerchantAccount> {
}