package com.catchdoll.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.catchdoll.server.entity.UserCoupon;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserCouponMapper extends BaseMapper<UserCoupon> {
}