package com.chat.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 群组响应
 */
@Data
public class GroupResponse {
    
    /**
     * 群组ID
     */
    private Long id;
    
    /**
     * 群组名称
     */
    private String name;
    
    /**
     * 群组头像
     */
    private String avatar;
    
    /**
     * 群组描述
     */
    private String description;
    
    /**
     * 群主ID
     */
    private Long ownerId;
    
    /**
     * 群主用户名
     */
    private String ownerUsername;
    
    /**
     * 群主昵称
     */
    private String ownerNickname;
    
    /**
     * 成员数量
     */
    private Integer memberCount;
    
    /**
     * 最大成员数
     */
    private Integer maxMemberCount;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
