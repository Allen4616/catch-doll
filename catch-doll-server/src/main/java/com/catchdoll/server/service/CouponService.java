package com.catchdoll.server.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catchdoll.server.entity.Coupon;
import com.catchdoll.server.mapper.CouponMapper;
import org.springframework.stereotype.Service;

@Service
public class CouponService extends ServiceImpl<CouponMapper, Coupon> {
}