package com.chat.dto.response;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 好友信息响应DTO
 */
@Data
public class FriendResponse {
    
    private Long id;
    private Long friendId;
    private String username;
    private String nickname;
    private String avatar;
    private String signature;
    private String remark;
    private String gender;
    private String birthday;
    private String region;
    private LocalDateTime createTime;
}
