package com.chat.service;

import com.chat.dto.response.MessageResponse;

/**
 * WebSocket消息推送服务
 */
public interface WebSocketService {
    
    /**
     * 推送消息给指定用户
     * @param userId 用户ID
     * @param message 消息内容
     */
    void sendMessageToUser(Long userId, MessageResponse message);
    
    /**
     * 推送会话更新通知
     * @param userId 用户ID
     * @param conversationId 会话ID
     */
    void sendConversationUpdate(Long userId, Long conversationId);
    
    /**
     * 推送未读数更新
     * @param userId 用户ID
     * @param unreadCount 未读数
     */
    void sendUnreadCountUpdate(Long userId, Integer unreadCount);
    
    /**
     * 推送消息给群组所有成员
     * @param groupId 群组ID
     * @param message 消息内容
     * @param excludeUserId 排除的用户ID（通常是发送者）
     */
    void sendMessageToGroup(Long groupId, MessageResponse message, Long excludeUserId);
}
