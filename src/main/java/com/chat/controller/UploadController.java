package com.chat.controller;

import com.chat.common.Result;
import com.chat.util.MinioUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/**
 * 文件上传控制器
 */
@Slf4j
@RestController
@RequestMapping("/upload")
public class UploadController {
    
    @Autowired
    private MinioUtil minioUtil;
    
    /**
     * 上传图片
     */
    @PostMapping("/image")
    public Result<Map<String, Object>> uploadImage(
            HttpServletRequest request,
            @RequestParam("file") MultipartFile file) {
        
        Long userId = (Long) request.getAttribute("userId");
        
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }
        
        // 检查文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return Result.error("只能上传图片文件");
        }
        
        // 检查文件大小（限制5MB）
        if (file.getSize() > 5 * 1024 * 1024) {
            return Result.error("图片大小不能超过5MB");
        }
        
        try {
            // 使用MinIO上传聊天图片
            String url = minioUtil.uploadImage(file);
            
            // 构造返回数据
            Map<String, Object> result = new HashMap<>();
            result.put("url", url);
            result.put("size", file.getSize());
            result.put("contentType", contentType);
            
            log.info("图片上传成功: userId={}, url={}", userId, url);
            
            return Result.success("上传成功", result);
            
        } catch (Exception e) {
            log.error("图片上传失败", e);
            return Result.error("图片上传失败: " + e.getMessage());
        }
    }
}
