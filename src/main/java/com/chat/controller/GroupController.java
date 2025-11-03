package com.chat.controller;

import com.chat.common.Result;
import com.chat.dto.request.CreateGroupRequest;
import com.chat.dto.request.UpdateGroupRequest;
import com.chat.dto.response.GroupMemberResponse;
import com.chat.dto.response.GroupResponse;
import com.chat.service.GroupService;
import com.chat.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 群组控制器
 */
@Slf4j
@RestController
@RequestMapping("/group")
public class GroupController {
    
    @Autowired
    private GroupService groupService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * 创建群组
     */
    @PostMapping
    public Result<GroupResponse> createGroup(@RequestBody CreateGroupRequest request,
                                    HttpServletRequest httpRequest) {
        String token = httpRequest.getHeader("Authorization").substring(7);
        Long userId = jwtUtil.getUserIdFromToken(token);
        
        log.info("创建群组请求: userId={}, groupName={}", userId, request.getName());
        GroupResponse group = groupService.createGroup(userId, request);
        return Result.success(group);
    }
    
    /**
     * 邀请成员加入群组
     */
    @PostMapping("/{groupId}/invite")
    public Result<Void> inviteMembers(@PathVariable Long groupId,
                             @RequestBody Map<String, List<Long>> body,
                             HttpServletRequest httpRequest) {
        String token = httpRequest.getHeader("Authorization").substring(7);
        Long userId = jwtUtil.getUserIdFromToken(token);
        
        List<Long> memberIds = body.get("memberIds");
        log.info("邀请成员请求: groupId={}, inviterId={}, memberIds={}", 
                groupId, userId, memberIds);
        
        groupService.inviteMembers(groupId, userId, memberIds);
        return Result.success();
    }
    
    /**
     * 获取群组信息
     */
    @GetMapping("/{groupId}")
    public Result<GroupResponse> getGroupInfo(@PathVariable Long groupId) {
        GroupResponse group = groupService.getGroupInfo(groupId);
        return Result.success(group);
    }
    
    /**
     * 获取用户的群组列表
     */
    @GetMapping("/my")
    public Result<List<GroupResponse>> getMyGroups(HttpServletRequest httpRequest) {
        String token = httpRequest.getHeader("Authorization").substring(7);
        Long userId = jwtUtil.getUserIdFromToken(token);
        
        List<GroupResponse> groups = groupService.getUserGroups(userId);
        return Result.success(groups);
    }
    
    /**
     * 更新群组信息
     */
    @PutMapping("/{groupId}")
    public Result<GroupResponse> updateGroupInfo(@PathVariable Long groupId,
                                        @RequestBody UpdateGroupRequest request,
                                        HttpServletRequest httpRequest) {
        String token = httpRequest.getHeader("Authorization").substring(7);
        Long userId = jwtUtil.getUserIdFromToken(token);
        
        log.info("更新群组信息请求: groupId={}, userId={}", groupId, userId);
        GroupResponse group = groupService.updateGroupInfo(groupId, userId, request);
        return Result.success(group);
    }
    
    /**
     * 获取群成员列表
     */
    @GetMapping("/{groupId}/members")
    public Result<List<GroupMemberResponse>> getGroupMembers(@PathVariable Long groupId) {
        List<GroupMemberResponse> members = groupService.getGroupMembers(groupId);
        return Result.success(members);
    }
    
    /**
     * 移除群成员
     */
    @DeleteMapping("/{groupId}/member/{memberId}")
    public Result<Void> removeMember(@PathVariable Long groupId,
                            @PathVariable Long memberId,
                            HttpServletRequest httpRequest) {
        String token = httpRequest.getHeader("Authorization").substring(7);
        Long userId = jwtUtil.getUserIdFromToken(token);
        
        log.info("移除群成员请求: groupId={}, operatorId={}, memberId={}", 
                groupId, userId, memberId);
        
        groupService.removeMember(groupId, userId, memberId);
        return Result.success();
    }
    
    /**
     * 设置/取消管理员
     */
    @PutMapping("/{groupId}/admin")
    public Result<Void> setAdmin(@PathVariable Long groupId,
                        @RequestBody Map<String, Object> body,
                        HttpServletRequest httpRequest) {
        String token = httpRequest.getHeader("Authorization").substring(7);
        Long userId = jwtUtil.getUserIdFromToken(token);
        
        Long memberId = Long.valueOf(body.get("memberId").toString());
        Boolean isAdmin = (Boolean) body.get("isAdmin");
        
        log.info("设置管理员请求: groupId={}, operatorId={}, memberId={}, isAdmin={}", 
                groupId, userId, memberId, isAdmin);
        
        groupService.setAdmin(groupId, userId, memberId, isAdmin);
        return Result.success();
    }
    
    /**
     * 转让群主
     */
    @PutMapping("/{groupId}/owner")
    public Result<Void> transferOwnership(@PathVariable Long groupId,
                                 @RequestBody Map<String, Long> body,
                                 HttpServletRequest httpRequest) {
        String token = httpRequest.getHeader("Authorization").substring(7);
        Long userId = jwtUtil.getUserIdFromToken(token);
        
        Long newOwnerId = body.get("newOwnerId");
        
        log.info("转让群主请求: groupId={}, currentOwnerId={}, newOwnerId={}", 
                groupId, userId, newOwnerId);
        
        groupService.transferOwnership(groupId, userId, newOwnerId);
        return Result.success();
    }
    
    /**
     * 退出群组
     */
    @PostMapping("/{groupId}/quit")
    public Result<Void> quitGroup(@PathVariable Long groupId,
                         HttpServletRequest httpRequest) {
        String token = httpRequest.getHeader("Authorization").substring(7);
        Long userId = jwtUtil.getUserIdFromToken(token);
        
        log.info("退出群组请求: groupId={}, userId={}", groupId, userId);
        
        groupService.quitGroup(groupId, userId);
        return Result.success();
    }
    
    /**
     * 解散群组
     */
    @DeleteMapping("/{groupId}")
    public Result<Void> dissolveGroup(@PathVariable Long groupId,
                             HttpServletRequest httpRequest) {
        String token = httpRequest.getHeader("Authorization").substring(7);
        Long userId = jwtUtil.getUserIdFromToken(token);
        
        log.info("解散群组请求: groupId={}, ownerId={}", groupId, userId);
        
        groupService.dissolveGroup(groupId, userId);
        return Result.success();
    }
    
    /**
     * 搜索群组
     */
    @GetMapping("/search")
    public Result<List<GroupResponse>> searchGroups(@RequestParam String keyword) {
        log.info("搜索群组请求: keyword={}", keyword);
        List<GroupResponse> groups = groupService.searchGroups(keyword);
        return Result.success(groups);
    }
    
    /**
     * 加入群组
     */
    @PostMapping("/{groupId}/join")
    public Result<Void> joinGroup(@PathVariable Long groupId,
                         HttpServletRequest httpRequest) {
        String token = httpRequest.getHeader("Authorization").substring(7);
        Long userId = jwtUtil.getUserIdFromToken(token);
        
        log.info("加入群组请求: groupId={}, userId={}", groupId, userId);
        
        groupService.joinGroup(groupId, userId);
        return Result.success();
    }
}
