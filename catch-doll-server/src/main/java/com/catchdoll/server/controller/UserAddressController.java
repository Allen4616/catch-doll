package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.entity.UserAddress;
import com.catchdoll.server.service.UserAddressService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/address")
@RequiredArgsConstructor
public class UserAddressController {

    private final UserAddressService userAddressService;

    @GetMapping("/list")
    public Result<Map<String, Object>> list(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        List<UserAddress> list = userAddressService.list(
            new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .orderByDesc(UserAddress::getIsDefault)
                .orderByDesc(UserAddress::getCreateTime)
        );

        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", list.size());
        return Result.success(data);
    }

    @GetMapping("/detail")
    public Result<UserAddress> detail(@RequestParam Long id, HttpServletRequest request) {
        UserAddress address = userAddressService.getById(id);
        if (address == null || !Objects.equals(address.getUserId(), getCurrentUserId(request))) {
            return Result.error("地址不存在");
        }
        return Result.success(address);
    }

    @PostMapping("/add")
    public Result<?> add(@RequestBody UserAddress address, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        address.setUserId(userId);
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            resetDefaultAddress(userId, null);
        }
        userAddressService.save(address);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody UserAddress address, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        UserAddress existing = userAddressService.getById(address.getId());
        if (existing == null || !Objects.equals(existing.getUserId(), userId)) {
            return Result.error("地址不存在");
        }
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            resetDefaultAddress(userId, address.getId());
        }
        address.setUserId(userId);
        userAddressService.updateById(address);
        return Result.success();
    }

    @DeleteMapping("/delete")
    public Result<?> delete(@RequestParam Long id, HttpServletRequest request) {
        UserAddress existing = userAddressService.getById(id);
        if (existing == null || !Objects.equals(existing.getUserId(), getCurrentUserId(request))) {
            return Result.error("地址不存在");
        }
        userAddressService.removeById(id);
        return Result.success();
    }

    private void resetDefaultAddress(Long userId, Long excludeId) {
        var update = userAddressService.update()
            .eq("user_id", userId)
            .eq("is_default", 1);
        if (excludeId != null) {
            update.ne("id", excludeId);
        }
        update.set("is_default", 0).update();
    }

    private Long getCurrentUserId(HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("未获取到用户身份");
        }
        return Long.parseLong(userId.toString());
    }
}
