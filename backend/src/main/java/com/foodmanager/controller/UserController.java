package com.foodmanager.controller;

import com.foodmanager.common.Result;
import com.foodmanager.dto.LoginRequest;
import com.foodmanager.dto.RegisterRequest;
import com.foodmanager.model.SysUser;
import com.foodmanager.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final SysUserService sysUserService;

    @PostMapping("/login")
    public Result<SysUser> login(@RequestBody LoginRequest request) {
        SysUser user = sysUserService.login(request);
        return Result.success(user);
    }

    @PostMapping("/register")
    public Result<String> register(@RequestBody RegisterRequest request) {
        sysUserService.register(request);
        return Result.success("注册成功");
    }

    @GetMapping("/info/{id}")
    public Result<SysUser> getUserInfo(@PathVariable Long id) {
        SysUser user = sysUserService.getUserById(id);
        return Result.success(user);
    }

    @PutMapping("/update")
    public Result<String> updateUser(@RequestBody SysUser user) {
        sysUserService.updateUser(user);
        return Result.success("更新成功");
    }
}
