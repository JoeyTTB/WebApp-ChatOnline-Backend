package com.chat.config;

import com.chat.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

import java.security.Principal;

/**
 * WebSocket通道拦截器
 * 用于处理STOMP连接时的用户认证
 */
@Slf4j
@Component
public class WebSocketChannelInterceptor implements ChannelInterceptor {
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        
        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            // 从STOMP连接头中获取token
            String authHeader = accessor.getFirstNativeHeader("Authorization");
            String userId = accessor.getFirstNativeHeader("userId");
            
            log.info("WebSocket CONNECT - Authorization: {}, userId: {}", 
                    authHeader != null ? "存在" : "不存在", userId);
            
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                try {
                    // 验证token
                    Long tokenUserId = jwtUtil.getUserIdFromToken(token);
                    String username = jwtUtil.getUsernameFromToken(token);
                    
                    log.info("Token验证成功: userId={}, username={}", tokenUserId, username);
                    
                    // 设置用户信息
                    Principal principal = () -> username;
                    accessor.setUser(principal);
                    
                    log.info("✅ WebSocket连接认证成功: userId={}, username={}", tokenUserId, username);
                } catch (Exception e) {
                    log.error("❌ Token验证失败: {}", e.getMessage());
                    return null; // 拒绝连接
                }
            } else {
                log.warn("⚠️ 未提供Authorization header");
            }
        }
        
        return message;
    }
}
