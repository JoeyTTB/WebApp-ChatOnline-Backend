package com.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chat.dto.request.SendMessageRequest;
import com.chat.dto.response.MessageResponse;
import com.chat.entity.Conversation;
import com.chat.entity.Friend;
import com.chat.entity.Group;
import com.chat.entity.GroupMember;
import com.chat.entity.Message;
import com.chat.entity.User;
import com.chat.exception.BusinessException;
import com.chat.mapper.ConversationMapper;
import com.chat.mapper.FriendMapper;
import com.chat.mapper.GroupMapper;
import com.chat.mapper.GroupMemberMapper;
import com.chat.mapper.MessageMapper;
import com.chat.mapper.UserMapper;
import com.chat.service.MessageService;
import com.chat.service.WebSocketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 消息服务实现类
 */
@Slf4j
@Service
public class MessageServiceImpl implements MessageService {
    
    @Autowired
    private MessageMapper messageMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private ConversationMapper conversationMapper;
    
    @Autowired
    private FriendMapper friendMapper;
    
    @Autowired
    private GroupMapper groupMapper;
    
    @Autowired
    private GroupMemberMapper groupMemberMapper;
    
    @Autowired
    private WebSocketService webSocketService;
    
    @Override
    @Transactional
    public MessageResponse sendMessage(Long fromUserId, SendMessageRequest request) {
        // 验证发送权限
        if ("single".equals(request.getChatType()) && request.getToUserId() != null) {
            // 单聊：验证是否为好友
            LambdaQueryWrapper<Friend> friendQuery = new LambdaQueryWrapper<>();
            friendQuery.eq(Friend::getUserId, fromUserId)
                      .eq(Friend::getFriendId, request.getToUserId());
            Long friendCount = friendMapper.selectCount(friendQuery);
            
            if (friendCount == 0) {
                throw new BusinessException("发送失败，请先添加对方为好友");
            }
        } else if ("group".equals(request.getChatType()) && request.getToGroupId() != null) {
            // 群聊：验证群组是否存在且用户是成员
            Group group = groupMapper.selectById(request.getToGroupId());
            if (group == null) {
                throw new BusinessException("群组不存在或已解散");
            }
            
            LambdaQueryWrapper<GroupMember> memberQuery = new LambdaQueryWrapper<>();
            memberQuery.eq(GroupMember::getGroupId, request.getToGroupId())
                      .eq(GroupMember::getUserId, fromUserId);
            Long memberCount = groupMemberMapper.selectCount(memberQuery);
            
            if (memberCount == 0) {
                throw new BusinessException("发送失败，您不是群成员");
            }
        }
        
        // 创建消息
        Message message = new Message();
        message.setFromUserId(fromUserId);
        message.setChatType(request.getChatType());
        message.setToUserId(request.getToUserId());
        message.setToGroupId(request.getToGroupId());
        message.setContent(request.getContent());
        message.setContentType(request.getContentType());
        message.setFileId(request.getFileId());
        message.setIsRecalled(0);
        message.setMentionedUserIds(request.getMentionedUserIds());
        
        messageMapper.insert(message);
        log.info("发送消息: fromUserId={}, toUserId={}, groupId={}, mentionedUserIds={}, content={}", 
                fromUserId, request.getToUserId(), request.getToGroupId(), 
                request.getMentionedUserIds(), request.getContent());
        
        // 更新会话信息
        updateConversation(fromUserId, request.getChatType(), 
                request.getToUserId(), request.getToGroupId(), message.getId());
        
        // 构造响应
        MessageResponse response = buildMessageResponse(message);
        
        // WebSocket推送消息给接收者
        if ("single".equals(request.getChatType()) && request.getToUserId() != null) {
            // 单聊：推送给接收者
            log.info("准备推送单聊消息: fromUserId={}, toUserId={}, content={}", 
                    fromUserId, request.getToUserId(), request.getContent());
            webSocketService.sendMessageToUser(request.getToUserId(), response);
            log.info("✅ 单聊消息推送完成: toUserId={}, messageId={}", 
                    request.getToUserId(), response.getId());
        } else if ("group".equals(request.getChatType()) && request.getToGroupId() != null) {
            // 群聊：推送给群组所有成员（排除发送者）
            log.info("准备推送群聊消息: fromUserId={}, groupId={}, content={}", 
                    fromUserId, request.getToGroupId(), request.getContent());
            webSocketService.sendMessageToGroup(request.getToGroupId(), response, fromUserId);
            log.info("✅ 群聊消息推送完成: groupId={}, messageId={}", 
                    request.getToGroupId(), response.getId());
        } else {
            log.warn("⚠️ 未推送消息: chatType={}, toUserId={}, toGroupId={}", 
                    request.getChatType(), request.getToUserId(), request.getToGroupId());
        }
        
        return response;
    }
    
    @Override
    public List<MessageResponse> getHistoryMessages(Long userId, Long conversationId, Integer page, Integer size) {
        // 获取会话信息
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null) {
            throw new BusinessException("会话不存在");
        }
        
        // 验证会话是否属于该用户
        if (!conversation.getUserId().equals(userId)) {
            throw new BusinessException("无权查看此会话");
        }
        
        // 查询消息
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getChatType, conversation.getType());
        
        if ("single".equals(conversation.getType())) {
            // 单聊：查询双方的消息
            wrapper.and(w -> w
                    .and(w1 -> w1.eq(Message::getFromUserId, userId)
                            .eq(Message::getToUserId, conversation.getTargetId()))
                    .or(w2 -> w2.eq(Message::getFromUserId, conversation.getTargetId())
                            .eq(Message::getToUserId, userId))
            );
        } else {
            // 群聊：查询群组的消息
            wrapper.eq(Message::getToGroupId, conversation.getTargetId());
        }
        
        wrapper.orderByDesc(Message::getCreateTime);
        
        // 手动分页：计算偏移量
        int offset = (page - 1) * size;
        wrapper.last("LIMIT " + offset + ", " + size);
        
        // 查询数据
        List<Message> messageList = messageMapper.selectList(wrapper);
        
        // 转换为响应对象
        List<MessageResponse> messages = messageList.stream()
                .map(this::buildMessageResponse)
                .collect(Collectors.toList());
        
        // 反转列表，使最新消息在最后
        java.util.Collections.reverse(messages);
        
        return messages;
    }
    
    @Override
    @Transactional
    public void markMessagesAsRead(Long userId, Long conversationId) {
        // 获取会话信息
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null) {
            throw new BusinessException("会话不存在");
        }
        
        // 验证会话是否属于该用户
        if (!conversation.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此会话");
        }
        
        // 重置未读数
        conversation.setUnreadCount(0);
        conversationMapper.updateById(conversation);
        
        log.info("标记消息已读: userId={}, conversationId={}", userId, conversationId);
    }
    
    /**
     * 更新会话信息
     */
    private void updateConversation(Long userId, String chatType, Long toUserId, 
                                    Long toGroupId, Long messageId) {
        // 更新发送者的会话
        Long targetId = "single".equals(chatType) ? toUserId : toGroupId;
        updateUserConversation(userId, chatType, targetId, messageId, userId);
        
        // 如果是单聊，更新接收者的会话
        if ("single".equals(chatType) && toUserId != null) {
            updateUserConversation(toUserId, chatType, userId, messageId, userId);
        }
        // 如果是群聊，更新所有群成员的会话（排除发送者）
        else if ("group".equals(chatType) && toGroupId != null) {
            updateGroupMembersConversation(toGroupId, messageId, userId);
        }
    }
    
    /**
     * 更新用户的会话
     */
    private void updateUserConversation(Long userId, String chatType, Long targetId, 
                                       Long messageId, Long senderId) {
        LambdaQueryWrapper<Conversation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Conversation::getUserId, userId)
               .eq(Conversation::getType, chatType)
               .eq(Conversation::getTargetId, targetId);
        
        Conversation conversation = conversationMapper.selectOne(wrapper);
        
        if (conversation == null) {
            // 创建新会话
            conversation = new Conversation();
            conversation.setUserId(userId);
            conversation.setType(chatType);
            conversation.setTargetId(targetId);
            conversation.setLastMessageId(messageId);
            conversation.setLastMessageTime(LocalDateTime.now());
            // 如果不是自己发的消息，未读数为1
            conversation.setUnreadCount(userId.equals(senderId) ? 0 : 1);
            conversationMapper.insert(conversation);
        } else {
            // 更新会话
            conversation.setLastMessageId(messageId);
            conversation.setLastMessageTime(LocalDateTime.now());
            // 如果不是自己发的消息，增加未读数
            if (!userId.equals(senderId)) {
                conversation.setUnreadCount(conversation.getUnreadCount() + 1);
            }
            conversationMapper.updateById(conversation);
        }
    }
    
    /**
     * 更新群组所有成员的会话（排除发送者）
     */
    private void updateGroupMembersConversation(Long groupId, Long messageId, Long senderId) {
        // 查询群组所有成员
        LambdaQueryWrapper<GroupMember> memberQuery = new LambdaQueryWrapper<>();
        memberQuery.eq(GroupMember::getGroupId, groupId);
        List<GroupMember> members = groupMemberMapper.selectList(memberQuery);
        
        // 更新每个成员的会话（排除发送者）
        for (GroupMember member : members) {
            if (!member.getUserId().equals(senderId)) {
                updateUserConversation(member.getUserId(), "group", groupId, messageId, senderId);
            }
        }
        
        log.info("更新群成员会话: groupId={}, memberCount={}, senderId={}", 
                groupId, members.size(), senderId);
    }
    
    /**
     * 构造消息响应对象
     */
    private MessageResponse buildMessageResponse(Message message) {
        MessageResponse response = new MessageResponse();
        response.setId(message.getId());
        response.setFromUserId(message.getFromUserId());
        response.setChatType(message.getChatType());
        response.setToUserId(message.getToUserId());
        response.setToGroupId(message.getToGroupId());
        response.setContent(message.getContent());
        response.setContentType(message.getContentType());
        response.setFileId(message.getFileId());
        response.setIsRecalled(message.getIsRecalled());
        response.setMentionedUserIds(message.getMentionedUserIds());
        response.setCreateTime(message.getCreateTime());
        
        // 获取发送者信息
        User fromUser = userMapper.selectById(message.getFromUserId());
        if (fromUser != null) {
            response.setFromUsername(fromUser.getUsername());
            response.setFromNickname(fromUser.getNickname());
            response.setFromAvatar(fromUser.getAvatar());
        }
        
        return response;
    }
}
