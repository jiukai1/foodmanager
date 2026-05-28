package com.foodmanager.service;

import com.foodmanager.dto.LoginRequest;
import com.foodmanager.dto.RegisterRequest;
import com.foodmanager.model.SysUser;

public interface SysUserService {
    /**
     * 用户登录
     */
    SysUser login(LoginRequest request);

    /**
     * 用户注册
     */
    void register(RegisterRequest request);

    /**
     * 根据ID获取用户信息
     */
    SysUser getUserById(Long id);

    /**
     * 根据用户名获取用户信息
     */
    SysUser getUserByUsername(String username);

    /**
     * 更新用户信息
     */
    void updateUser(SysUser user);
}
