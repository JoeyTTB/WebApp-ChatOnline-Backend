package com.chat.controller;

import com.chat.common.Result;
import com.chat.dto.response.FileUploadResponse;
import com.chat.service.FileService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传控制器
 */
@Slf4j
@RestController
@RequestMapping("/upload")
public class FileController {
    
    @Autowired
    private FileService fileService;
    
    /**
     * 上传头像
     */
    @PostMapping("/avatar")
    public Result<FileUploadResponse> uploadAvatar(
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        FileUploadResponse response = fileService.uploadAvatar(file, userId);
        return Result.success(response);
    }
    
    /**
     * 上传文件
     */
    @PostMapping("/file")
    public Result<FileUploadResponse> uploadFile(@RequestParam("file") MultipartFile file) {
        FileUploadResponse response = fileService.uploadFile(file);
        return Result.success(response);
    }
}
