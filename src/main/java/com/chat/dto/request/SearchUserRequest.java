package com.chat.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 搜索用户请求DTO
 */
@Data
public class SearchUserRequest {

    @NotBlank(message = "搜索关键词不能为空")
    private String keyword;

    private Integer page = 1;

    private Integer size = 20;
}
