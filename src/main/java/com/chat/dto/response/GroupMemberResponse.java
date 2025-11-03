package com.chat.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 群成员响应
 */
@Data
public class GroupMemberResponse {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 昵称
     */
    private String nickname;
    
    /**
     * 头像
     */
    private String avatar;
    
    /**
     * 角色：owner/member
     */
    private String role;
    
    /**
     * 群昵称
     */
    private String groupNickname;
    
    /**
     * 加入时间
     */
    private LocalDateTime joinTime;
}
