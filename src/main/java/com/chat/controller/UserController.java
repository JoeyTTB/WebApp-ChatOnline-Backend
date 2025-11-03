package com.chat.controller;

import com.chat.common.Result;
import com.chat.dto.request.SearchUserRequest;
import com.chat.dto.request.UpdatePasswordRequest;
import com.chat.dto.request.UpdateUserInfoRequest;
import com.chat.dto.response.UserInfoResponse;
import com.chat.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户控制器
 */
@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    public Result<UserInfoResponse> getCurrentUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserInfoResponse userInfo = userService.getCurrentUserInfo(userId);
        return Result.success(userInfo);
    }
    
    /**
     * 根据用户ID获取用户信息
     */
    @GetMapping("/{userId}")
    public Result<UserInfoResponse> getUserInfo(@PathVariable Long userId) {
        UserInfoResponse userInfo = userService.getUserInfo(userId);
        return Result.success(userInfo);
    }
    
    /**
     * 更新用户信息
     */
    @PutMapping("/info")
    public Result<UserInfoResponse> updateUserInfo(
            HttpServletRequest request,
            @Valid @RequestBody UpdateUserInfoRequest updateRequest) {
        Long userId = (Long) request.getAttribute("userId");
        UserInfoResponse userInfo = userService.updateUserInfo(userId, updateRequest);
        return Result.success(userInfo);
    }
    
    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result<Void> updatePassword(
            HttpServletRequest request,
            @Valid @RequestBody UpdatePasswordRequest updateRequest) {
        Long userId = (Long) request.getAttribute("userId");
        userService.updatePassword(userId, updateRequest);
        return Result.success("密码修改成功", null);
    }
    
    /**
     * 搜索用户
     */
    @PostMapping("/search")
    public Result<List<UserInfoResponse>> searchUsers(@Valid @RequestBody SearchUserRequest searchRequest) {
        List<UserInfoResponse> users = userService.searchUsers(searchRequest);
        return Result.success(users);
    }
}
