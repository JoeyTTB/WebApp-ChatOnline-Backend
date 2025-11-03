package com.chat.controller;

import com.chat.common.Result;
import com.chat.dto.request.HandleFriendRequestDTO;
import com.chat.dto.request.SendFriendRequestDTO;
import com.chat.dto.response.FriendRequestResponse;
import com.chat.dto.response.FriendResponse;
import com.chat.service.FriendService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 好友控制器
 */
@Slf4j
@RestController
@RequestMapping("/friend")
public class FriendController {
    
    @Autowired
    private FriendService friendService;
    
    /**
     * 发送好友申请
     */
    @PostMapping("/request")
    public Result<Void> sendFriendRequest(
            HttpServletRequest request,
            @Valid @RequestBody SendFriendRequestDTO sendRequest) {
        Long userId = (Long) request.getAttribute("userId");
        friendService.sendFriendRequest(userId, sendRequest);
        return Result.success("好友申请已发送", null);
    }
    
    /**
     * 处理好友申请
     */
    @PostMapping("/handle")
    public Result<Void> handleFriendRequest(
            HttpServletRequest request,
            @Valid @RequestBody HandleFriendRequestDTO handleRequest) {
        Long userId = (Long) request.getAttribute("userId");
        friendService.handleFriendRequest(userId, handleRequest);
        return Result.success("处理成功", null);
    }
    
    /**
     * 获取收到的好友申请列表
     */
    @GetMapping("/requests")
    public Result<List<FriendRequestResponse>> getFriendRequests(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<FriendRequestResponse> requests = friendService.getFriendRequests(userId);
        return Result.success(requests);
    }
    
    /**
     * 获取发出的好友申请列表
     */
    @GetMapping("/requests/sent")
    public Result<List<FriendRequestResponse>> getSentFriendRequests(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<FriendRequestResponse> requests = friendService.getSentFriendRequests(userId);
        return Result.success(requests);
    }
    
    /**
     * 获取好友列表
     */
    @GetMapping("/list")
    public Result<List<FriendResponse>> getFriendList(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<FriendResponse> friends = friendService.getFriendList(userId);
        return Result.success(friends);
    }
    
    /**
     * 删除好友
     */
    @DeleteMapping("/{friendId}")
    public Result<Void> deleteFriend(
            HttpServletRequest request,
            @PathVariable Long friendId) {
        Long userId = (Long) request.getAttribute("userId");
        friendService.deleteFriend(userId, friendId);
        return Result.success("删除好友成功", null);
    }
    
    /**
     * 更新好友备注
     */
    @PutMapping("/{friendId}/remark")
    public Result<Void> updateFriendRemark(
            HttpServletRequest request,
            @PathVariable Long friendId,
            @RequestParam String remark) {
        Long userId = (Long) request.getAttribute("userId");
        friendService.updateFriendRemark(userId, friendId, remark);
        return Result.success("备注更新成功", null);
    }
}
