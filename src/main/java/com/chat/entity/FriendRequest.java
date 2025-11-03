package com.chat.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 好友申请实体类
 */
@Data
@TableName("friend_request")
public class FriendRequest {
    
    /**
     * 申请ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 申请人ID
     */
    private Long fromUserId;
    
    /**
     * 接收人ID
     */
    private Long toUserId;
    
    /**
     * 申请消息
     */
    private String message;
    
    /**
     * 状态：pending/accepted/rejected
     */
    private String status;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    /**
     * 逻辑删除
     */
    @TableLogic
    private Integer deleted;
}
