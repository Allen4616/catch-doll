package com.catchdoll.server.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catchdoll.server.entity.UserAddress;
import com.catchdoll.server.mapper.UserAddressMapper;
import org.springframework.stereotype.Service;

@Service
public class UserAddressService extends ServiceImpl<UserAddressMapper, UserAddress> {
}