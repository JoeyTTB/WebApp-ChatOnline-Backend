package com.chat.dto.response;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 好友申请响应DTO
 */
@Data
public class FriendRequestResponse {
    
    private Long id;
    private Long fromUserId;
    private String fromUsername;
    private String fromNickname;
    private String fromAvatar;
    private String message;
    private String status;
    private LocalDateTime createTime;
}
