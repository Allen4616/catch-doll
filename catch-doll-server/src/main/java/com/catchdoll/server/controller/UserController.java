package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catchdoll.server.common.JwtUtils;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.dto.user.LoginRequest;
import com.catchdoll.server.dto.user.RegisterRequest;
import com.catchdoll.server.dto.user.UserStatusUpdateRequest;
import com.catchdoll.server.dto.user.UserUpdateRequest;
import com.catchdoll.server.entity.User;
import com.catchdoll.server.enums.UserRole;
import com.catchdoll.server.service.AuthService;
import com.catchdoll.server.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final JwtUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;

    @GetMapping("/list")
    public Result<Map<String, Object>> list(
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) Integer userType,
        @RequestParam(required = false) Integer status,
        @RequestParam(required = false) String keyword
    ) {
        authService.requireAdmin();
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (userType != null) {
            wrapper.eq(User::getUserType, userType);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                .or().like(User::getNickname, keyword)
                .or().like(User::getPhone, keyword));
        }
        wrapper.orderByDesc(User::getCreateTime);
        Page<User> result = userService.page(pageParam, wrapper);
        result.getRecords().forEach(user -> user.setPassword(null));
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        return Result.success(data);
    }

    @GetMapping("/detail")
    public Result<User> detail(@RequestParam Long id) {
        authService.requireAdmin();
        User user = userService.getById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }

    @PostMapping("/register")
    public Result<?> register(@RequestBody RegisterRequest request) {
        Long count = userService.count(new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (count > 0) {
            return Result.error("用户名已存在");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setUserType(UserRole.BUYER.getCode());
        user.setStatus(1);
        userService.save(user);
        return Result.success();
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest request) {
        User user = userService.getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return Result.error("密码错误");
        }
        if (user.getStatus() == 0) {
            return Result.error("账号已被禁用");
        }
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getUserType());
        user.setLastLoginTime(LocalDateTime.now());
        userService.updateById(user);
        user.setPassword(null);
        Map<String, Object> data = new HashMap<>();
        data.put("user", user);
        data.put("token", token);
        return Result.success(data);
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody UserUpdateRequest request) {
        authService.requireAdmin();
        User existing = userService.getById(request.getId());
        if (existing == null) {
            return Result.error("用户不存在");
        }
        existing.setNickname(request.getNickname());
        existing.setAvatar(request.getAvatar());
        existing.setPhone(request.getPhone());
        existing.setEmail(request.getEmail());
        if (request.getUserType() != null) {
            existing.setUserType(request.getUserType());
        }
        userService.updateById(existing);
        return Result.success();
    }

    @PutMapping("/status")
    public Result<?> updateStatus(@RequestBody UserStatusUpdateRequest request) {
        authService.requireAdmin();
        User existing = userService.getById(request.getId());
        if (existing == null) {
            return Result.error("用户不存在");
        }
        existing.setStatus(request.getStatus());
        userService.updateById(existing);
        return Result.success();
    }

    @DeleteMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        authService.requireAdmin();
        userService.removeById(id);
        return Result.success();
    }
}
