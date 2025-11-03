package com.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chat.dto.request.LoginRequest;
import com.chat.dto.request.RegisterRequest;
import com.chat.dto.response.LoginResponse;
import com.chat.dto.response.UserInfoResponse;
import com.chat.entity.User;
import com.chat.exception.BusinessException;
import com.chat.mapper.UserMapper;
import com.chat.service.AuthService;
import com.chat.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现类
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    @Override
    public void register(RegisterRequest request) {
        // 1. 验证两次密码是否一致
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException("两次密码不一致");
        }
        
        // 2. 检查用户名是否已存在
        User existUser = userMapper.selectOne(
            new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername())
        );
        if (existUser != null) {
            throw new BusinessException("用户名已存在");
        }
        
        // 3. 创建用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getUsername()); // 默认昵称为用户名
        user.setAvatar(""); // 默认头像
        user.setSignature(""); // 默认签名
        user.setStatus("normal");
        
        userMapper.insert(user);
        log.info("用户注册成功: {}", request.getUsername());
    }
    
    @Override
    public LoginResponse login(LoginRequest request) {
        // 1. 查询用户
        User user = userMapper.selectOne(
            new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername())
        );
        
        if (user == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        
        // 2. 验证密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        
        // 3. 检查用户状态
        if ("disabled".equals(user.getStatus())) {
            throw new BusinessException(403, "账号已被禁用");
        }
        
        // 4. 生成Token
        String token = jwtUtil.generateToken(user.getUsername(), user.getId());
        
        // 5. 存储Token到Redis（用于登出）
        redisTemplate.opsForValue().set(
            "token:" + user.getId(), 
            token, 
            7, 
            TimeUnit.DAYS
        );
        
        // 6. 构造响应
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        
        UserInfoResponse userInfo = new UserInfoResponse();
        BeanUtils.copyProperties(user, userInfo);
        response.setUserInfo(userInfo);
        
        log.info("用户登录成功: {}", request.getUsername());
        return response;
    }
    
    @Override
    public void logout(Long userId) {
        // 删除Redis中的Token
        redisTemplate.delete("token:" + userId);
        log.info("用户登出成功: userId={}", userId);
    }
}
