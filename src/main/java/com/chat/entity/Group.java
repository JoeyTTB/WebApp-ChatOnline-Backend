package com.chat.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 群组实体类
 */
@Data
@TableName("`group`")  // group是MySQL关键字，需要用反引号
public class Group {
    
    /**
     * 群组ID
     */
    @TableId(type = IdType.AUTO)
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
