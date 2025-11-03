package com.chat.dto.request;

import lombok.Data;

/**
 * 发送消息请求DTO
 */
@Data
public class SendMessageRequest {
    
    private String chatType;      // single/group
    private Long toUserId;        // 接收者ID（单聊）
    private Long toGroupId;       // 群组ID（群聊）
    private String content;       // 消息内容
    private String contentType;   // text/image/file/voice/video/emoji
    private Long fileId;          // 文件ID（如果是文件消息）
    private String mentionedUserIds; // @提醒的用户ID列表（JSON格式）
}
