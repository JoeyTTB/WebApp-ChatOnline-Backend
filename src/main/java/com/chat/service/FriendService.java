package com.chat.service;

import com.chat.dto.request.HandleFriendRequestDTO;
import com.chat.dto.request.SendFriendRequestDTO;
import com.chat.dto.response.FriendRequestResponse;
import com.chat.dto.response.FriendResponse;

import java.util.List;

/**
 * 好友服务接口
 */
public interface FriendService {
    
    /**
     * 发送好友申请
     */
    void sendFriendRequest(Long userId, SendFriendRequestDTO request);
    
    /**
     * 处理好友申请
     */
    void handleFriendRequest(Long userId, HandleFriendRequestDTO request);
    
    /**
     * 获取收到的好友申请列表
     */
    List<FriendRequestResponse> getFriendRequests(Long userId);
    
    /**
     * 获取发出的好友申请列表
     */
    List<FriendRequestResponse> getSentFriendRequests(Long userId);
    
    /**
     * 获取好友列表
     */
    List<FriendResponse> getFriendList(Long userId);
    
    /**
     * 删除好友
     */
    void deleteFriend(Long userId, Long friendId);
    
    /**
     * 更新好友备注
     */
    void updateFriendRemark(Long userId, Long friendId, String remark);
}
