package com.chat.controller;

import com.chat.common.Result;
import com.chat.dto.response.ConversationResponse;
import com.chat.service.ConversationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 会话控制器
 */
@Slf4j
@RestController
@RequestMapping("/conversation")
public class ConversationController {
    
    @Autowired
    private ConversationService conversationService;
    
    /**
     * 获取会话列表
     */
    @GetMapping("/list")
    public Result<List<ConversationResponse>> getConversationList(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<ConversationResponse> conversations = conversationService.getConversationList(userId);
        return Result.success(conversations);
    }
    
    /**
     * 创建或获取会话
     */
    @PostMapping
    public Result<Long> createConversation(
            HttpServletRequest request,
            @RequestParam String type,
            @RequestParam Long targetId) {
        Long userId = (Long) request.getAttribute("userId");
        Long conversationId = conversationService.getOrCreateConversation(userId, type, targetId);
        return Result.success("会话创建成功", conversationId);
    }
    
    /**
     * 删除会话
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteConversation(
            HttpServletRequest request,
            @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        conversationService.deleteConversation(userId, id);
        return Result.success("会话删除成功", null);
    }
}
