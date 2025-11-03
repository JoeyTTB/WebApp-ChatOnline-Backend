package com.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chat.dto.request.CreateGroupRequest;
import com.chat.dto.request.UpdateGroupRequest;
import com.chat.dto.response.GroupMemberResponse;
import com.chat.dto.response.GroupResponse;
import com.chat.entity.Group;
import com.chat.entity.GroupMember;
import com.chat.entity.User;
import com.chat.mapper.GroupMapper;
import com.chat.mapper.GroupMemberMapper;
import com.chat.mapper.UserMapper;
import com.chat.service.ConversationService;
import com.chat.service.GroupService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 群组服务实现
 */
@Slf4j
@Service
public class GroupServiceImpl implements GroupService {
    
    @Autowired
    private GroupMapper groupMapper;
    
    @Autowired
    private GroupMemberMapper groupMemberMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private ConversationService conversationService;
    
    @Override
    @Transactional
    public GroupResponse createGroup(Long userId, CreateGroupRequest request) {
        log.info("创建群组: userId={}, groupName={}", userId, request.getName());
        
        // 1. 创建群组
        Group group = new Group();
        group.setName(request.getName());
        group.setAvatar(request.getAvatar());
        group.setDescription(request.getDescription());
        group.setOwnerId(userId);
        group.setMemberCount(1 + (request.getMemberIds() != null ? request.getMemberIds().size() : 0));
        group.setMaxMemberCount(500); // 默认最大500人
        
        groupMapper.insert(group);
        log.info("✅ 群组创建成功: groupId={}", group.getId());
        
        // 2. 添加群主为成员
        GroupMember ownerMember = new GroupMember();
        ownerMember.setGroupId(group.getId());
        ownerMember.setUserId(userId);
        ownerMember.setRole("owner");
        groupMemberMapper.insert(ownerMember);
        
        // 3. 添加初始成员
        if (request.getMemberIds() != null && !request.getMemberIds().isEmpty()) {
            for (Long memberId : request.getMemberIds()) {
                GroupMember member = new GroupMember();
                member.setGroupId(group.getId());
                member.setUserId(memberId);
                member.setRole("member");
                groupMemberMapper.insert(member);
            }
            log.info("✅ 添加初始成员: count={}", request.getMemberIds().size());
        }
        
        // 4. 为所有成员创建群聊会话（包括群主）
        try {
            // 为群主创建会话
            conversationService.getOrCreateConversation(userId, "group", group.getId());
            log.info("为群主创建会话: userId={}, groupId={}", userId, group.getId());
            
            // 为初始成员创建会话
            if (request.getMemberIds() != null && !request.getMemberIds().isEmpty()) {
                for (Long memberId : request.getMemberIds()) {
                    conversationService.getOrCreateConversation(memberId, "group", group.getId());
                }
                log.info("为初始成员创建会话: count={}", request.getMemberIds().size());
            }
        } catch (Exception e) {
            log.error("创建群聊会话失败", e);
            // 不影响群组创建，继续执行
        }
        
        // 5. 构造响应
        return buildGroupResponse(group);
    }
    
    @Override
    @Transactional
    public void inviteMembers(Long groupId, Long inviterId, List<Long> memberIds) {
        log.info("邀请成员加入群组: groupId={}, inviterId={}, memberIds={}", 
                groupId, inviterId, memberIds);
        
        // 1. 检查群组是否存在
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new RuntimeException("群组不存在");
        }
        
        // 2. 检查邀请者是否是群成员
        LambdaQueryWrapper<GroupMember> inviterQuery = new LambdaQueryWrapper<>();
        inviterQuery.eq(GroupMember::getGroupId, groupId)
                   .eq(GroupMember::getUserId, inviterId);
        GroupMember inviterMember = groupMemberMapper.selectOne(inviterQuery);
        if (inviterMember == null) {
            throw new RuntimeException("您不是群成员，无法邀请");
        }
        
        // 3. 添加新成员
        int addedCount = 0;
        List<Long> newMemberIds = new ArrayList<>();
        for (Long memberId : memberIds) {
            // 检查是否已经是成员
            LambdaQueryWrapper<GroupMember> memberQuery = new LambdaQueryWrapper<>();
            memberQuery.eq(GroupMember::getGroupId, groupId)
                       .eq(GroupMember::getUserId, memberId);
            Long count = groupMemberMapper.selectCount(memberQuery);
            
            if (count == 0) {
                GroupMember newMember = new GroupMember();
                newMember.setGroupId(groupId);
                newMember.setUserId(memberId);
                newMember.setRole("member");
                groupMemberMapper.insert(newMember);
                addedCount++;
                newMemberIds.add(memberId);
            }
        }
        
        // 4. 更新群组成员数量
        if (addedCount > 0) {
            group.setMemberCount(group.getMemberCount() + addedCount);
            groupMapper.updateById(group);
            log.info("✅ 邀请成员成功: addedCount={}", addedCount);
            
            // 5. 为新成员创建群聊会话
            try {
                for (Long memberId : newMemberIds) {
                    conversationService.getOrCreateConversation(memberId, "group", groupId);
                }
                log.info("为新成员创建会话: count={}", newMemberIds.size());
            } catch (Exception e) {
                log.error("创建群聊会话失败", e);
                // 不影响邀请成员，继续执行
            }
        }
    }
    
    @Override
    public GroupResponse getGroupInfo(Long groupId) {
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new RuntimeException("群组不存在");
        }
        return buildGroupResponse(group);
    }
    
    @Override
    public List<GroupResponse> getUserGroups(Long userId) {
        // 1. 查询用户加入的所有群组
        LambdaQueryWrapper<GroupMember> query = new LambdaQueryWrapper<>();
        query.eq(GroupMember::getUserId, userId);
        List<GroupMember> memberList = groupMemberMapper.selectList(query);
        
        if (memberList.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 2. 查询群组信息
        List<Long> groupIds = memberList.stream()
                .map(GroupMember::getGroupId)
                .collect(Collectors.toList());
        
        List<Group> groups = groupMapper.selectBatchIds(groupIds);
        
        // 3. 构造响应
        return groups.stream()
                .map(this::buildGroupResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public GroupResponse updateGroupInfo(Long groupId, Long userId, UpdateGroupRequest request) {
        log.info("更新群组信息: groupId={}, userId={}", groupId, userId);
        
        // 1. 检查群组是否存在
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new RuntimeException("群组不存在");
        }
        
        // 2. 检查权限（只有群主可以修改）
        if (!group.getOwnerId().equals(userId)) {
            throw new RuntimeException("只有群主可以修改群组信息");
        }
        
        // 3. 更新群组信息
        if (request.getName() != null) {
            group.setName(request.getName());
        }
        if (request.getAvatar() != null) {
            group.setAvatar(request.getAvatar());
        }
        if (request.getDescription() != null) {
            group.setDescription(request.getDescription());
        }
        
        groupMapper.updateById(group);
        log.info("✅ 群组信息更新成功: groupId={}", groupId);
        
        return buildGroupResponse(group);
    }
    
    @Override
    public List<GroupMemberResponse> getGroupMembers(Long groupId) {
        log.info("获取群成员列表: groupId={}", groupId);
        
        // 1. 检查群组是否存在
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new RuntimeException("群组不存在");
        }
        
        // 2. 查询群成员
        LambdaQueryWrapper<GroupMember> query = new LambdaQueryWrapper<>();
        query.eq(GroupMember::getGroupId, groupId)
             .orderByDesc(GroupMember::getJoinTime);
        List<GroupMember> members = groupMemberMapper.selectList(query);
        
        // 3. 构造响应
        return members.stream()
                .map(this::buildGroupMemberResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * 构造群组响应对象
     */
    private GroupResponse buildGroupResponse(Group group) {
        GroupResponse response = new GroupResponse();
        response.setId(group.getId());
        response.setName(group.getName());
        response.setAvatar(group.getAvatar());
        response.setDescription(group.getDescription());
        response.setOwnerId(group.getOwnerId());
        response.setMemberCount(group.getMemberCount());
        response.setMaxMemberCount(group.getMaxMemberCount());
        response.setCreateTime(group.getCreateTime());
        
        // 获取群主信息
        User owner = userMapper.selectById(group.getOwnerId());
        if (owner != null) {
            response.setOwnerUsername(owner.getUsername());
            response.setOwnerNickname(owner.getNickname());
        }
        
        return response;
    }
    
    /**
     * 构造群成员响应对象
     */
    private GroupMemberResponse buildGroupMemberResponse(GroupMember member) {
        GroupMemberResponse response = new GroupMemberResponse();
        response.setUserId(member.getUserId());
        response.setRole(member.getRole());
        response.setGroupNickname(member.getNickname());
        response.setJoinTime(member.getJoinTime());
        
        // 获取用户信息
        User user = userMapper.selectById(member.getUserId());
        if (user != null) {
            response.setUsername(user.getUsername());
            response.setNickname(user.getNickname());
            response.setAvatar(user.getAvatar());
        }
        
        return response;
    }
    
    @Override
    @Transactional
    public void removeMember(Long groupId, Long operatorId, Long memberId) {
        log.info("移除群成员: groupId={}, operatorId={}, memberId={}", groupId, operatorId, memberId);
        
        // 1. 检查群组是否存在
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new RuntimeException("群组不存在");
        }
        
        // 2. 检查操作者权限（群主或管理员）
        LambdaQueryWrapper<GroupMember> operatorQuery = new LambdaQueryWrapper<>();
        operatorQuery.eq(GroupMember::getGroupId, groupId)
                    .eq(GroupMember::getUserId, operatorId);
        GroupMember operator = groupMemberMapper.selectOne(operatorQuery);
        
        if (operator == null) {
            throw new RuntimeException("您不是群成员");
        }
        
        if (!"owner".equals(operator.getRole()) && !"admin".equals(operator.getRole())) {
            throw new RuntimeException("只有群主或管理员可以移除成员");
        }
        
        // 3. 检查被移除者
        LambdaQueryWrapper<GroupMember> memberQuery = new LambdaQueryWrapper<>();
        memberQuery.eq(GroupMember::getGroupId, groupId)
                   .eq(GroupMember::getUserId, memberId);
        GroupMember member = groupMemberMapper.selectOne(memberQuery);
        
        if (member == null) {
            throw new RuntimeException("该用户不是群成员");
        }
        
        // 4. 不能移除群主
        if ("owner".equals(member.getRole())) {
            throw new RuntimeException("不能移除群主");
        }
        
        // 5. 管理员不能移除其他管理员
        if ("admin".equals(operator.getRole()) && "admin".equals(member.getRole())) {
            throw new RuntimeException("管理员不能移除其他管理员");
        }
        
        // 6. 删除成员
        groupMemberMapper.deleteById(member.getId());
        
        // 7. 更新群组成员数量
        group.setMemberCount(group.getMemberCount() - 1);
        groupMapper.updateById(group);
        
        log.info("✅ 移除群成员成功: groupId={}, memberId={}", groupId, memberId);
    }
    
    @Override
    @Transactional
    public void setAdmin(Long groupId, Long operatorId, Long memberId, boolean isAdmin) {
        log.info("设置管理员: groupId={}, operatorId={}, memberId={}, isAdmin={}", 
                groupId, operatorId, memberId, isAdmin);
        
        // 1. 检查群组是否存在
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new RuntimeException("群组不存在");
        }
        
        // 2. 检查操作者是否是群主
        if (!group.getOwnerId().equals(operatorId)) {
            throw new RuntimeException("只有群主可以设置管理员");
        }
        
        // 3. 检查目标成员
        LambdaQueryWrapper<GroupMember> memberQuery = new LambdaQueryWrapper<>();
        memberQuery.eq(GroupMember::getGroupId, groupId)
                   .eq(GroupMember::getUserId, memberId);
        GroupMember member = groupMemberMapper.selectOne(memberQuery);
        
        if (member == null) {
            throw new RuntimeException("该用户不是群成员");
        }
        
        // 4. 不能设置群主为管理员
        if ("owner".equals(member.getRole())) {
            throw new RuntimeException("不能设置群主为管理员");
        }
        
        // 5. 更新角色
        String newRole = isAdmin ? "admin" : "member";
        member.setRole(newRole);
        groupMemberMapper.updateById(member);
        
        log.info("✅ 设置管理员成功: groupId={}, memberId={}, role={}", groupId, memberId, newRole);
    }
    
    @Override
    @Transactional
    public void transferOwnership(Long groupId, Long currentOwnerId, Long newOwnerId) {
        log.info("转让群主: groupId={}, currentOwnerId={}, newOwnerId={}", 
                groupId, currentOwnerId, newOwnerId);
        
        // 1. 检查群组是否存在
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new RuntimeException("群组不存在");
        }
        
        // 2. 检查当前用户是否是群主
        if (!group.getOwnerId().equals(currentOwnerId)) {
            throw new RuntimeException("只有群主可以转让群主");
        }
        
        // 3. 检查新群主是否是群成员
        LambdaQueryWrapper<GroupMember> newOwnerQuery = new LambdaQueryWrapper<>();
        newOwnerQuery.eq(GroupMember::getGroupId, groupId)
                     .eq(GroupMember::getUserId, newOwnerId);
        GroupMember newOwnerMember = groupMemberMapper.selectOne(newOwnerQuery);
        
        if (newOwnerMember == null) {
            throw new RuntimeException("新群主必须是群成员");
        }
        
        // 4. 查询当前群主成员记录
        LambdaQueryWrapper<GroupMember> currentOwnerQuery = new LambdaQueryWrapper<>();
        currentOwnerQuery.eq(GroupMember::getGroupId, groupId)
                        .eq(GroupMember::getUserId, currentOwnerId);
        GroupMember currentOwnerMember = groupMemberMapper.selectOne(currentOwnerQuery);
        
        // 5. 更新群组的群主ID
        group.setOwnerId(newOwnerId);
        groupMapper.updateById(group);
        
        // 6. 更新新群主的角色
        newOwnerMember.setRole("owner");
        groupMemberMapper.updateById(newOwnerMember);
        
        // 7. 将原群主降为普通成员
        if (currentOwnerMember != null) {
            currentOwnerMember.setRole("member");
            groupMemberMapper.updateById(currentOwnerMember);
        }
        
        log.info("✅ 转让群主成功: groupId={}, newOwnerId={}", groupId, newOwnerId);
    }
    
    @Override
    @Transactional
    public void quitGroup(Long groupId, Long userId) {
        log.info("退出群组: groupId={}, userId={}", groupId, userId);
        
        // 1. 检查群组是否存在
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new RuntimeException("群组不存在");
        }
        
        // 2. 检查用户是否是群成员
        LambdaQueryWrapper<GroupMember> memberQuery = new LambdaQueryWrapper<>();
        memberQuery.eq(GroupMember::getGroupId, groupId)
                   .eq(GroupMember::getUserId, userId);
        GroupMember member = groupMemberMapper.selectOne(memberQuery);
        
        if (member == null) {
            throw new RuntimeException("您不是群成员");
        }
        
        // 3. 群主不能直接退出，需要先转让群主或解散群组
        if ("owner".equals(member.getRole())) {
            throw new RuntimeException("群主不能直接退出群组，请先转让群主或解散群组");
        }
        
        // 4. 删除成员记录
        groupMemberMapper.deleteById(member.getId());
        
        // 5. 更新群组成员数量
        group.setMemberCount(group.getMemberCount() - 1);
        groupMapper.updateById(group);
        
        log.info("✅ 退出群组成功: groupId={}, userId={}", groupId, userId);
    }
    
    @Override
    @Transactional
    public void dissolveGroup(Long groupId, Long ownerId) {
        log.info("解散群组: groupId={}, ownerId={}", groupId, ownerId);
        
        // 1. 检查群组是否存在
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new RuntimeException("群组不存在");
        }
        
        // 2. 检查是否是群主
        if (!group.getOwnerId().equals(ownerId)) {
            throw new RuntimeException("只有群主可以解散群组");
        }
        
        // 3. 删除所有群成员
        LambdaQueryWrapper<GroupMember> memberQuery = new LambdaQueryWrapper<>();
        memberQuery.eq(GroupMember::getGroupId, groupId);
        groupMemberMapper.delete(memberQuery);
        
        // 4. 删除群组
        groupMapper.deleteById(groupId);
        
        log.info("✅ 解散群组成功: groupId={}", groupId);
    }
    
    @Override
    public List<GroupResponse> searchGroups(String keyword) {
        log.info("搜索群组: keyword={}", keyword);
        
        if (keyword == null || keyword.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        // 搜索群组名称或描述包含关键词的群组
        LambdaQueryWrapper<Group> query = new LambdaQueryWrapper<>();
        query.like(Group::getName, keyword)
             .or()
             .like(Group::getDescription, keyword)
             .orderByDesc(Group::getMemberCount)  // 按成员数量排序
             .last("LIMIT 50");  // 限制返回数量
        
        List<Group> groups = groupMapper.selectList(query);
        
        // 构造响应
        List<GroupResponse> responses = groups.stream()
                .map(this::buildGroupResponse)
                .collect(Collectors.toList());
        
        log.info("✅ 搜索到 {} 个群组", responses.size());
        return responses;
    }
    
    @Override
    @Transactional
    public void joinGroup(Long groupId, Long userId) {
        log.info("申请加入群组: groupId={}, userId={}", groupId, userId);
        
        // 1. 检查群组是否存在
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new RuntimeException("群组不存在");
        }
        
        // 2. 检查是否已经是成员
        LambdaQueryWrapper<GroupMember> memberQuery = new LambdaQueryWrapper<>();
        memberQuery.eq(GroupMember::getGroupId, groupId)
                   .eq(GroupMember::getUserId, userId);
        Long count = groupMemberMapper.selectCount(memberQuery);
        
        if (count > 0) {
            throw new RuntimeException("您已经是群成员");
        }
        
        // 3. 检查群组是否已满
        if (group.getMemberCount() >= group.getMaxMemberCount()) {
            throw new RuntimeException("群组人数已满");
        }
        
        // 4. 直接加入群组（简化版，不需要审核）
        GroupMember newMember = new GroupMember();
        newMember.setGroupId(groupId);
        newMember.setUserId(userId);
        newMember.setRole("member");
        groupMemberMapper.insert(newMember);
        
        // 5. 更新群组成员数量
        group.setMemberCount(group.getMemberCount() + 1);
        groupMapper.updateById(group);
        
        // 6. 自动创建群聊会话
        try {
            conversationService.getOrCreateConversation(userId, "group", groupId);
            log.info("自动创建群聊会话: groupId={}, userId={}", groupId, userId);
        } catch (Exception e) {
            log.error("创建群聊会话失败", e);
            // 不影响加入群组，继续执行
        }
        
        log.info("✅ 加入群组成功: groupId={}, userId={}", groupId, userId);
    }
}
