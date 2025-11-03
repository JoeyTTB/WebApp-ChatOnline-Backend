package com.chat.service;

import com.chat.dto.request.LoginRequest;
import com.chat.dto.request.RegisterRequest;
import com.chat.dto.response.LoginResponse;

/**
 * 认证服务接口
 */
public interface AuthService {
    
    /**
     * 用户注册
     * @param request 注册请求
     */
    void register(RegisterRequest request);
    
    /**
     * 用户登录
     * @param request 登录请求
     * @return 登录响应（包含token和用户信息）
     */
    LoginResponse login(LoginRequest request);
    
    /**
     * 用户登出
     * @param userId 用户ID
     */
    void logout(Long userId);
}
