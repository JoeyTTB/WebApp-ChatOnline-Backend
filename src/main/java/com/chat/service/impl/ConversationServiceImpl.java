package com.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chat.dto.response.ConversationResponse;
import com.chat.entity.Conversation;
import com.chat.entity.Group;
import com.chat.entity.User;
import com.chat.exception.BusinessException;
import com.chat.mapper.ConversationMapper;
import com.chat.mapper.GroupMapper;
import com.chat.mapper.UserMapper;
import com.chat.service.ConversationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 会话服务实现类
 */
@Slf4j
@Service
public class ConversationServiceImpl implements ConversationService {
    
    @Autowired
    private ConversationMapper conversationMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private GroupMapper groupMapper;
    
    @Override
    public List<ConversationResponse> getConversationList(Long userId) {
        // 查询用户的所有会话
        LambdaQueryWrapper<Conversation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Conversation::getUserId, userId)
               .orderByDesc(Conversation::getLastMessageTime);
        
        List<Conversation> conversations = conversationMapper.selectList(wrapper);
        
        return conversations.stream().map(conv -> {
            ConversationResponse response = new ConversationResponse();
            response.setId(conv.getId());
            response.setType(conv.getType());
            response.setTargetId(conv.getTargetId());
            response.setLastMessage(""); // 暂时为空，后续从消息表获取
            response.setLastMessageTime(conv.getLastMessageTime());
            response.setUnreadCount(conv.getUnreadCount());
            
            // 获取目标用户信息（单聊）
            if ("single".equals(conv.getType())) {
                User targetUser = userMapper.selectById(conv.getTargetId());
                if (targetUser != null) {
                    response.setTargetName(targetUser.getNickname());
                    response.setTargetAvatar(targetUser.getAvatar());
                }
            }
            // 获取群组信息（群聊）
            else if ("group".equals(conv.getType())) {
                Group group = groupMapper.selectById(conv.getTargetId());
                if (group != null) {
                    response.setTargetName(group.getName());
                    response.setTargetAvatar(group.getAvatar());
                }
            }
            
            return response;
        }).collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public Long getOrCreateConversation(Long userId, String type, Long targetId) {
        // 查询是否已存在会话
        LambdaQueryWrapper<Conversation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Conversation::getUserId, userId)
               .eq(Conversation::getType, type)
               .eq(Conversation::getTargetId, targetId);
        
        Conversation conversation = conversationMapper.selectOne(wrapper);
        
        if (conversation != null) {
            return conversation.getId();
        }
        
        // 创建新会话
        conversation = new Conversation();
        conversation.setUserId(userId);
        conversation.setType(type);
        conversation.setTargetId(targetId);
        conversation.setUnreadCount(0);
        conversation.setLastMessageTime(LocalDateTime.now());
        
        conversationMapper.insert(conversation);
        log.info("创建会话: userId={}, type={}, targetId={}", userId, type, targetId);
        
        return conversation.getId();
    }
    
    @Override
    @Transactional
    public void deleteConversation(Long userId, Long conversationId) {
        // 验证会话是否属于该用户
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null) {
            throw new BusinessException("会话不存在");
        }
        
        if (!conversation.getUserId().equals(userId)) {
            throw new BusinessException("无权删除此会话");
        }
        
        conversationMapper.deleteById(conversationId);
        log.info("删除会话: userId={}, conversationId={}", userId, conversationId);
    }
}
