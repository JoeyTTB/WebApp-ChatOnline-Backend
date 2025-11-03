package com.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chat.dto.request.HandleFriendRequestDTO;
import com.chat.dto.request.SendFriendRequestDTO;
import com.chat.dto.response.FriendRequestResponse;
import com.chat.dto.response.FriendResponse;
import com.chat.entity.Friend;
import com.chat.entity.FriendRequest;
import com.chat.entity.User;
import com.chat.exception.BusinessException;
import com.chat.mapper.FriendMapper;
import com.chat.mapper.FriendRequestMapper;
import com.chat.mapper.UserMapper;
import com.chat.service.ConversationService;
import com.chat.service.FriendService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 好友服务实现类
 */
@Slf4j
@Service
public class FriendServiceImpl implements FriendService {
    
    @Autowired
    private FriendMapper friendMapper;
    
    @Autowired
    private FriendRequestMapper friendRequestMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private ConversationService conversationService;
    
    @Override
    @Transactional
    public void sendFriendRequest(Long userId, SendFriendRequestDTO request) {
        // 验证不能添加自己为好友
        if (userId.equals(request.getFriendId())) {
            throw new BusinessException("不能添加自己为好友");
        }
        
        // 验证目标用户是否存在
        User targetUser = userMapper.selectById(request.getFriendId());
        if (targetUser == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 检查是否已经是好友
        LambdaQueryWrapper<Friend> friendWrapper = new LambdaQueryWrapper<>();
        friendWrapper.eq(Friend::getUserId, userId)
                    .eq(Friend::getFriendId, request.getFriendId());
        if (friendMapper.selectCount(friendWrapper) > 0) {
            throw new BusinessException("已经是好友关系");
        }
        
        // 检查是否已经发送过申请
        LambdaQueryWrapper<FriendRequest> requestWrapper = new LambdaQueryWrapper<>();
        requestWrapper.eq(FriendRequest::getFromUserId, userId)
                     .eq(FriendRequest::getToUserId, request.getFriendId())
                     .eq(FriendRequest::getStatus, "pending");
        if (friendRequestMapper.selectCount(requestWrapper) > 0) {
            throw new BusinessException("已经发送过好友申请，请等待对方处理");
        }
        
        // 创建好友申请
        FriendRequest friendRequest = new FriendRequest();
        friendRequest.setFromUserId(userId);
        friendRequest.setToUserId(request.getFriendId());
        friendRequest.setMessage(request.getMessage());
        friendRequest.setStatus("pending");
        friendRequestMapper.insert(friendRequest);
        
        log.info("发送好友申请成功: fromUserId={}, toUserId={}", userId, request.getFriendId());
    }
    
    @Override
    @Transactional
    public void handleFriendRequest(Long userId, HandleFriendRequestDTO request) {
        // 查询好友申请
        FriendRequest friendRequest = friendRequestMapper.selectById(request.getRequestId());
        if (friendRequest == null) {
            throw new BusinessException("好友申请不存在");
        }
        
        // 验证是否是接收人
        if (!friendRequest.getToUserId().equals(userId)) {
            throw new BusinessException("无权处理此申请");
        }
        
        // 验证申请状态
        if (!"pending".equals(friendRequest.getStatus())) {
            throw new BusinessException("申请已处理");
        }
        
        // 处理申请
        if ("accept".equals(request.getAction())) {
            // 接受申请，建立好友关系
            friendRequest.setStatus("accepted");
            
            // 双向添加好友关系
            Friend friend1 = new Friend();
            friend1.setUserId(friendRequest.getFromUserId());
            friend1.setFriendId(friendRequest.getToUserId());
            friendMapper.insert(friend1);
            
            Friend friend2 = new Friend();
            friend2.setUserId(friendRequest.getToUserId());
            friend2.setFriendId(friendRequest.getFromUserId());
            friendMapper.insert(friend2);
            
            // 自动为双方创建会话
            try {
                conversationService.getOrCreateConversation(
                    friendRequest.getFromUserId(), "single", friendRequest.getToUserId());
                conversationService.getOrCreateConversation(
                    friendRequest.getToUserId(), "single", friendRequest.getFromUserId());
                log.info("自动创建好友会话: user1={}, user2={}", 
                    friendRequest.getFromUserId(), friendRequest.getToUserId());
            } catch (Exception e) {
                log.error("创建好友会话失败", e);
                // 不影响好友关系建立，继续执行
            }
            
            log.info("接受好友申请: requestId={}", request.getRequestId());
        } else if ("reject".equals(request.getAction())) {
            // 拒绝申请
            friendRequest.setStatus("rejected");
            log.info("拒绝好友申请: requestId={}", request.getRequestId());
        } else {
            throw new BusinessException("无效的操作类型");
        }
        
        friendRequestMapper.updateById(friendRequest);
    }
    
    @Override
    public List<FriendRequestResponse> getFriendRequests(Long userId) {
        // 查询收到的好友申请（只显示pending状态）
        LambdaQueryWrapper<FriendRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FriendRequest::getToUserId, userId)
               .eq(FriendRequest::getStatus, "pending")
               .orderByDesc(FriendRequest::getCreateTime);
        
        List<FriendRequest> requests = friendRequestMapper.selectList(wrapper);
        
        return requests.stream().map(req -> {
            FriendRequestResponse response = new FriendRequestResponse();
            response.setId(req.getId());
            response.setFromUserId(req.getFromUserId());
            response.setMessage(req.getMessage());
            response.setStatus(req.getStatus());
            response.setCreateTime(req.getCreateTime());
            
            // 获取申请人信息
            User fromUser = userMapper.selectById(req.getFromUserId());
            if (fromUser != null) {
                response.setFromUsername(fromUser.getUsername());
                response.setFromNickname(fromUser.getNickname());
                response.setFromAvatar(fromUser.getAvatar());
            }
            
            return response;
        }).collect(Collectors.toList());
    }
    
    @Override
    public List<FriendRequestResponse> getSentFriendRequests(Long userId) {
        // 查询发出的好友申请（显示所有状态）
        LambdaQueryWrapper<FriendRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FriendRequest::getFromUserId, userId)
               .orderByDesc(FriendRequest::getCreateTime);
        
        List<FriendRequest> requests = friendRequestMapper.selectList(wrapper);
        
        return requests.stream().map(req -> {
            FriendRequestResponse response = new FriendRequestResponse();
            response.setId(req.getId());
            response.setFromUserId(req.getToUserId()); // 对于发出的申请，显示接收人信息
            response.setMessage(req.getMessage());
            response.setStatus(req.getStatus());
            response.setCreateTime(req.getCreateTime());
            
            // 获取接收人信息
            User toUser = userMapper.selectById(req.getToUserId());
            if (toUser != null) {
                response.setFromUsername(toUser.getUsername());
                response.setFromNickname(toUser.getNickname());
                response.setFromAvatar(toUser.getAvatar());
            }
            
            return response;
        }).collect(Collectors.toList());
    }
    
    @Override
    public List<FriendResponse> getFriendList(Long userId) {
        // 查询好友列表
        LambdaQueryWrapper<Friend> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Friend::getUserId, userId)
               .orderByDesc(Friend::getCreateTime);
        
        List<Friend> friends = friendMapper.selectList(wrapper);
        
        return friends.stream().map(friend -> {
            FriendResponse response = new FriendResponse();
            response.setId(friend.getId());
            response.setFriendId(friend.getFriendId());
            response.setRemark(friend.getRemark());
            response.setCreateTime(friend.getCreateTime());
            
            // 获取好友信息
            User friendUser = userMapper.selectById(friend.getFriendId());
            if (friendUser != null) {
                response.setUsername(friendUser.getUsername());
                response.setNickname(friendUser.getNickname());
                response.setAvatar(friendUser.getAvatar());
                response.setSignature(friendUser.getSignature());
                response.setGender(friendUser.getGender());
                response.setBirthday(friendUser.getBirthday() != null ? friendUser.getBirthday().toString() : null);
                response.setRegion(friendUser.getRegion());
            }
            
            return response;
        }).collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void deleteFriend(Long userId, Long friendId) {
        // 删除双向好友关系
        LambdaQueryWrapper<Friend> wrapper1 = new LambdaQueryWrapper<>();
        wrapper1.eq(Friend::getUserId, userId)
                .eq(Friend::getFriendId, friendId);
        friendMapper.delete(wrapper1);
        
        LambdaQueryWrapper<Friend> wrapper2 = new LambdaQueryWrapper<>();
        wrapper2.eq(Friend::getUserId, friendId)
                .eq(Friend::getFriendId, userId);
        friendMapper.delete(wrapper2);
        
        log.info("删除好友成功: userId={}, friendId={}", userId, friendId);
    }
    
    @Override
    public void updateFriendRemark(Long userId, Long friendId, String remark) {
        // 查询好友关系
        LambdaQueryWrapper<Friend> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Friend::getUserId, userId)
               .eq(Friend::getFriendId, friendId);
        Friend friend = friendMapper.selectOne(wrapper);
        
        if (friend == null) {
            throw new BusinessException("好友关系不存在");
        }
        
        // 更新备注
        friend.setRemark(remark);
        friendMapper.updateById(friend);
        
        log.info("更新好友备注成功: userId={}, friendId={}, remark={}", userId, friendId, remark);
    }
}
