package com.chat.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 处理好友申请DTO
 */
@Data
public class HandleFriendRequestDTO {
    
    @NotNull(message = "申请ID不能为空")
    private Long requestId;
    
    @NotBlank(message = "操作类型不能为空")
    private String action; // accept 或 reject
}
