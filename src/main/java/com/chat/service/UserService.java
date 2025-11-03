package com.chat.service;

import com.chat.dto.request.SearchUserRequest;
import com.chat.dto.request.UpdatePasswordRequest;
import com.chat.dto.request.UpdateUserInfoRequest;
import com.chat.dto.response.UserInfoResponse;

import java.util.List;

/**
 * 用户服务接口
 */
public interface UserService {
    
    /**
     * 获取当前用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    UserInfoResponse getCurrentUserInfo(Long userId);
    
    /**
     * 根据用户ID获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    UserInfoResponse getUserInfo(Long userId);
    
    /**
     * 更新用户信息
     * @param userId 用户ID
     * @param request 更新请求
     * @return 更新后的用户信息
     */
    UserInfoResponse updateUserInfo(Long userId, UpdateUserInfoRequest request);
    
    /**
     * 修改密码
     * @param userId 用户ID
     * @param request 修改密码请求
     */
    void updatePassword(Long userId, UpdatePasswordRequest request);
    
    /**
     * 搜索用户
     * @param request 搜索请求
     * @return 用户列表
     */
    List<UserInfoResponse> searchUsers(SearchUserRequest request);
}
