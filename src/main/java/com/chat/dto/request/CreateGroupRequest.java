package com.chat.dto.request;

import lombok.Data;

import java.util.List;

/**
 * 创建群组请求
 */
@Data
public class CreateGroupRequest {
    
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
    
    /**
     * 初始成员ID列表（不包括创建者）
     */
    private List<Long> memberIds;
}
