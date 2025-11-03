package com.chat.service;

import com.chat.dto.response.ConversationResponse;

import java.util.List;

/**
 * 会话服务接口
 */
public interface ConversationService {
    
    /**
     * 获取用户的会话列表
     */
    List<ConversationResponse> getConversationList(Long userId);
    
    /**
     * 创建或获取会话
     */
    Long getOrCreateConversation(Long userId, String type, Long targetId);
    
    /**
     * 删除会话
     */
    void deleteConversation(Long userId, Long conversationId);
}
