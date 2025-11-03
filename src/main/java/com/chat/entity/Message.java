package com.chat.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消息实体类
 */
@Data
@TableName("message")
public class Message {
    
    /**
     * 消息ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 发送者ID
     */
    private Long fromUserId;
    
    /**
     * 聊天类型：single/group
     */
    private String chatType;
    
    /**
     * 接收者ID（单聊）
     */
    private Long toUserId;
    
    /**
     * 群组ID（群聊）
     */
    private Long toGroupId;
    
    /**
     * 消息内容
     */
    private String content;
    
    /**
     * 内容类型：text/image/file/voice/video/emoji
     */
    private String contentType;
    
    /**
     * 文件ID（如果是文件消息）
     */
    private Long fileId;
    
    /**
     * 是否撤回：0-否，1-是
     */
    private Integer isRecalled;
    
    /**
     * @提醒的用户ID列表（JSON格式，如："[1,2,3]"）
     */
    private String mentionedUserIds;
    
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
