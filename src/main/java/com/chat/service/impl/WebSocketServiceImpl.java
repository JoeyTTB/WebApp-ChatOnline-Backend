package com.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chat.dto.response.MessageResponse;
import com.chat.entity.GroupMember;
import com.chat.entity.User;
import com.chat.mapper.GroupMemberMapper;
import com.chat.mapper.UserMapper;
import com.chat.service.WebSocketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * WebSocket消息推送服务实现
 */
@Slf4j
@Service
public class WebSocketServiceImpl implements WebSocketService {
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private GroupMemberMapper groupMemberMapper;
    
    @Override
    public void sendMessageToUser(Long userId, MessageResponse message) {
        try {
            // 根据userId查询username
            User user = userMapper.selectById(userId);
            if (user == null) {
                log.error("❌ 用户不存在: userId={}", userId);
                return;
            }
            
            String username = user.getUsername();
            log.info("📤 准备推送消息: userId={}, username={}, messageId={}", 
                    userId, username, message.getId());
            
            // 发送到 /user/{username}/queue/messages
            // Spring WebSocket会根据username找到对应的WebSocket会话
            messagingTemplate.convertAndSendToUser(
                username,  // 使用username而不是userId
                "/queue/messages",
                message
            );
            log.info("✅ 推送消息成功: userId={}, username={}, messageId={}", 
                    userId, username, message.getId());
        } catch (Exception e) {
            log.error("❌ 推送消息失败: userId={}", userId, e);
        }
    }
    
    @Override
    public void sendConversationUpdate(Long userId, Long conversationId) {
        try {
            User user = userMapper.selectById(userId);
            if (user == null) {
                log.error("❌ 用户不存在: userId={}", userId);
                return;
            }
            
            Map<String, Object> update = new HashMap<>();
            update.put("type", "conversation_update");
            update.put("conversationId", conversationId);
            update.put("timestamp", System.currentTimeMillis());
            
            messagingTemplate.convertAndSendToUser(
                user.getUsername(),
                "/queue/conversation",
                update
            );
            log.info("✅ 推送会话更新: userId={}, username={}, conversationId={}", 
                    userId, user.getUsername(), conversationId);
        } catch (Exception e) {
            log.error("❌ 推送会话更新失败: userId={}", userId, e);
        }
    }
    
    @Override
    public void sendUnreadCountUpdate(Long userId, Integer unreadCount) {
        try {
            User user = userMapper.selectById(userId);
            if (user == null) {
                log.error("❌ 用户不存在: userId={}", userId);
                return;
            }
            
            Map<String, Object> update = new HashMap<>();
            update.put("type", "unread_count");
            update.put("count", unreadCount);
            update.put("timestamp", System.currentTimeMillis());
            
            messagingTemplate.convertAndSendToUser(
                user.getUsername(),
                "/queue/unread",
                update
            );
            log.info("✅ 推送未读数更新: userId={}, username={}, count={}", 
                    userId, user.getUsername(), unreadCount);
        } catch (Exception e) {
            log.error("❌ 推送未读数更新失败: userId={}", userId, e);
        }
    }
    
    @Override
    public void sendMessageToGroup(Long groupId, MessageResponse message, Long excludeUserId) {
        try {
            log.info("📤 准备推送群消息: groupId={}, messageId={}, excludeUserId={}", 
                    groupId, message.getId(), excludeUserId);
            
            // 查询群组所有成员
            LambdaQueryWrapper<GroupMember> query = new LambdaQueryWrapper<>();
            query.eq(GroupMember::getGroupId, groupId);
            List<GroupMember> members = groupMemberMapper.selectList(query);
            
            int successCount = 0;
            int failCount = 0;
            
            // 推送给每个成员（排除发送者）
            for (GroupMember member : members) {
                if (excludeUserId != null && member.getUserId().equals(excludeUserId)) {
                    continue; // 跳过发送者
                }
                
                try {
                    User user = userMapper.selectById(member.getUserId());
                    if (user != null) {
                        messagingTemplate.convertAndSendToUser(
                            user.getUsername(),
                            "/queue/messages",
                            message
                        );
                        successCount++;
                        log.debug("✅ 推送给群成员: userId={}, username={}", 
                                member.getUserId(), user.getUsername());
                    }
                } catch (Exception e) {
                    failCount++;
                    log.error("❌ 推送给群成员失败: userId={}", member.getUserId(), e);
                }
            }
            
            log.info("✅ 群消息推送完成: groupId={}, 成功={}, 失败={}", 
                    groupId, successCount, failCount);
        } catch (Exception e) {
            log.error("❌ 推送群消息失败: groupId={}", groupId, e);
        }
    }
}
