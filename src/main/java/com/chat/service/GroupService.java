package com.chat.service;

import com.chat.dto.request.CreateGroupRequest;
import com.chat.dto.request.UpdateGroupRequest;
import com.chat.dto.response.GroupMemberResponse;
import com.chat.dto.response.GroupResponse;

import java.util.List;

/**
 * 群组服务接口
 */
public interface GroupService {
    
    /**
     * 创建群组
     */
    GroupResponse createGroup(Long userId, CreateGroupRequest request);
    
    /**
     * 邀请成员加入群组
     */
    void inviteMembers(Long groupId, Long inviterId, List<Long> memberIds);
    
    /**
     * 获取群组信息
     */
    GroupResponse getGroupInfo(Long groupId);
    
    /**
     * 获取用户的群组列表
     */
    List<GroupResponse> getUserGroups(Long userId);
    
    /**
     * 更新群组信息
     */
    GroupResponse updateGroupInfo(Long groupId, Long userId, UpdateGroupRequest request);
    
    /**
     * 获取群成员列表
     */
    List<GroupMemberResponse> getGroupMembers(Long groupId);
    
    /**
     * 移除群成员
     */
    void removeMember(Long groupId, Long operatorId, Long memberId);
    
    /**
     * 设置/取消管理员
     */
    void setAdmin(Long groupId, Long operatorId, Long memberId, boolean isAdmin);
    
    /**
     * 转让群主
     */
    void transferOwnership(Long groupId, Long currentOwnerId, Long newOwnerId);
    
    /**
     * 退出群组
     */
    void quitGroup(Long groupId, Long userId);
    
    /**
     * 解散群组
     */
    void dissolveGroup(Long groupId, Long ownerId);
    
    /**
     * 搜索群组
     */
    List<GroupResponse> searchGroups(String keyword);
    
    /**
     * 申请加入群组
     */
    void joinGroup(Long groupId, Long userId);
}
