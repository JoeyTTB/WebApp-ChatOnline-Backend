package com.chat.dto.request;

import lombok.Data;

/**
 * 更新群组请求
 */
@Data
public class UpdateGroupRequest {
    
    /**
     * 群组名称
     */
    private String name;
    
    /**
     * 群组头像URL
     */
    private String avatar;
    
    /**
     * 群组描述
     */
    private String description;
}
