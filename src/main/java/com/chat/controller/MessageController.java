package com.chat.controller;

import com.chat.common.Result;
import com.chat.dto.request.SendMessageRequest;
import com.chat.dto.response.MessageResponse;
import com.chat.service.MessageService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 消息控制器
 */
@Slf4j
@RestController
@RequestMapping("/message")
public class MessageController {
    
    @Autowired
    private MessageService messageService;
    
    /**
     * 发送消息
     */
    @PostMapping("/send")
    public Result<MessageResponse> sendMessage(
            HttpServletRequest request,
            @RequestBody SendMessageRequest messageRequest) {
        Long userId = (Long) request.getAttribute("userId");
        MessageResponse message = messageService.sendMessage(userId, messageRequest);
        return Result.success("消息发送成功", message);
    }
    
    /**
     * 获取历史消息
     */
    @GetMapping("/history")
    public Result<List<MessageResponse>> getHistoryMessages(
            HttpServletRequest request,
            @RequestParam Long conversationId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Long userId = (Long) request.getAttribute("userId");
        List<MessageResponse> messages = messageService.getHistoryMessages(userId, conversationId, page, size);
        return Result.success(messages);
    }
    
    /**
     * 标记消息为已读
     */
    @PutMapping("/read")
    public Result<Void> markMessagesAsRead(
            HttpServletRequest request,
            @RequestParam Long conversationId) {
        Long userId = (Long) request.getAttribute("userId");
        messageService.markMessagesAsRead(userId, conversationId);
        return Result.success("消息已读", null);
    }
}
