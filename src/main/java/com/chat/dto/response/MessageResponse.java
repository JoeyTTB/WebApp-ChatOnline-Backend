package com.chat.dto.response;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 消息响应DTO
 */
@Data
public class MessageResponse {
    
    private Long id;
    private Long fromUserId;
    private String fromUsername;
    private String fromNickname;
    private String fromAvatar;
    private String chatType;
    private Long toUserId;
    private Long toGroupId;
    private String content;
    private String contentType;
    private Long fileId;
    private Integer isRecalled;
    private String mentionedUserIds; // @提醒的用户ID列表（JSON格式）
    private LocalDateTime createTime;
}
