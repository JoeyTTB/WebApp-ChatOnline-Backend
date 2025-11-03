package com.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chat.dto.request.SearchUserRequest;
import com.chat.dto.request.UpdatePasswordRequest;
import com.chat.dto.request.UpdateUserInfoRequest;
import com.chat.dto.response.UserInfoResponse;
import com.chat.entity.User;
import com.chat.exception.BusinessException;
import com.chat.mapper.UserMapper;
import com.chat.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    @Override
    public UserInfoResponse getCurrentUserInfo(Long userId) {
        return getUserInfo(userId);
    }
    
    @Override
    public UserInfoResponse getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        
        UserInfoResponse response = new UserInfoResponse();
        BeanUtils.copyProperties(user, response);
        return response;
    }
    
    @Override
    public UserInfoResponse updateUserInfo(Long userId, UpdateUserInfoRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        
        // 更新用户信息
        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }
        if (request.getSignature() != null) {
            user.setSignature(request.getSignature());
        }
        if (request.getGender() != null) {
            user.setGender(request.getGender());
        }
        if (request.getBirthday() != null) {
            user.setBirthday(request.getBirthday());
        }
        if (request.getRegion() != null) {
            user.setRegion(request.getRegion());
        }
        
        userMapper.updateById(user);
        log.info("用户信息更新成功: userId={}", userId);
        
        UserInfoResponse response = new UserInfoResponse();
        BeanUtils.copyProperties(user, response);
        return response;
    }
    
    @Override
    public void updatePassword(Long userId, UpdatePasswordRequest request) {
        // 验证两次密码是否一致
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException("两次密码不一致");
        }
        
        // 查询用户
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        
        // 验证旧密码
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException("旧密码错误");
        }
        
        // 更新密码
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userMapper.updateById(user);
        log.info("密码修改成功: userId={}", userId);
    }
    
    @Override
    public List<UserInfoResponse> searchUsers(SearchUserRequest request) {
        // 计算分页参数
        int offset = (request.getPage() - 1) * request.getSize();
        
        // 搜索用户（用户名或昵称包含关键词）
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w
            .like(User::getUsername, request.getKeyword())
            .or()
            .like(User::getNickname, request.getKeyword())
        );
        wrapper.eq(User::getStatus, "normal");
        wrapper.last("LIMIT " + offset + ", " + request.getSize());
        
        List<User> users = userMapper.selectList(wrapper);
        
        return users.stream()
            .map(user -> {
                UserInfoResponse response = new UserInfoResponse();
                BeanUtils.copyProperties(user, response);
                return response;
            })
            .collect(Collectors.toList());
    }
}
