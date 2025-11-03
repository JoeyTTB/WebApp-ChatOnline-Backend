package com.chat.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 发送好友申请DTO
 */
@Data
public class SendFriendRequestDTO {
    
    @NotNull(message = "好友ID不能为空")
    private Long friendId;
    
    @Size(max = 200, message = "申请消息长度不能超过200个字符")
    private String message;
}
