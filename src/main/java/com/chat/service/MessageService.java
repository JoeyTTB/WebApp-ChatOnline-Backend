package com.chat.service;

import com.chat.dto.request.SendMessageRequest;
import com.chat.dto.response.MessageResponse;

import java.util.List;

/**
 * 消息服务接口
 */
public interface MessageService {
    
    /**
     * 发送消息
     */
    MessageResponse sendMessage(Long fromUserId, SendMessageRequest request);
    
    /**
     * 获取历史消息
     */
    List<MessageResponse> getHistoryMessages(Long userId, Long conversationId, Integer page, Integer size);
    
    /**
     * 标记消息为已读
     */
    void markMessagesAsRead(Long userId, Long conversationId);
}
