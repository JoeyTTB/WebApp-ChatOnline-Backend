package com.chat.dto.response;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 会话响应DTO
 */
@Data
public class ConversationResponse {
    
    private Long id;
    private String type;
    private Long targetId;
    private String targetName;
    private String targetAvatar;
    private String lastMessage;
    private LocalDateTime lastMessageTime;
    private Integer unreadCount;
}
