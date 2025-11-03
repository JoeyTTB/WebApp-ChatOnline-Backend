package com.chat.service;

import com.chat.dto.response.FileUploadResponse;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件服务接口
 */
public interface FileService {
    
    /**
     * 上传头像
     * @param file 文件
     * @param userId 用户ID
     * @return 文件上传响应
     */
    FileUploadResponse uploadAvatar(MultipartFile file, Long userId);
    
    /**
     * 上传文件
     * @param file 文件
     * @return 文件上传响应
     */
    FileUploadResponse uploadFile(MultipartFile file);
}
