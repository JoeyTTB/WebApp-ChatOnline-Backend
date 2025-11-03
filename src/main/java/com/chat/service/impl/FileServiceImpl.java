package com.chat.service.impl;

import com.chat.dto.response.FileUploadResponse;
import com.chat.entity.User;
import com.chat.exception.BusinessException;
import com.chat.mapper.UserMapper;
import com.chat.service.FileService;
import com.chat.util.MinioUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件服务实现类
 */
@Slf4j
@Service
public class FileServiceImpl implements FileService {
    
    @Autowired
    private MinioUtil minioUtil;
    
    @Autowired
    private UserMapper userMapper;
    
    @Override
    public FileUploadResponse uploadAvatar(MultipartFile file, Long userId) {
        // 验证文件
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }
        
        // 上传到MinIO
        String url = minioUtil.uploadAvatar(file);
        
        // 更新用户头像
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setAvatar(url);
            userMapper.updateById(user);
            log.info("用户头像更新成功: userId={}", userId);
        }
        
        // 构造响应
        FileUploadResponse response = new FileUploadResponse();
        response.setUrl(url);
        response.setFileName(file.getOriginalFilename());
        response.setFileSize(file.getSize());
        response.setContentType(file.getContentType());
        
        return response;
    }
    
    @Override
    public FileUploadResponse uploadFile(MultipartFile file) {
        // 验证文件
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }
        
        // 上传到MinIO
        String url = minioUtil.uploadFile(file, "files/");
        
        // 构造响应
        FileUploadResponse response = new FileUploadResponse();
        response.setUrl(url);
        response.setFileName(file.getOriginalFilename());
        response.setFileSize(file.getSize());
        response.setContentType(file.getContentType());
        
        return response;
    }
}
