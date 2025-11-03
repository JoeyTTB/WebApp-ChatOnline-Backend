package com.chat.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/**
 * 更新用户信息请求DTO
 */
@Data
public class UpdateUserInfoRequest {

    @Size(max = 50, message = "昵称长度不能超过50个字符")
    private String nickname;

    @Size(max = 500, message = "头像URL长度不能超过500个字符")
    private String avatar;

    @Size(max = 200, message = "个性签名长度不能超过200个字符")
    private String signature;

    private String gender; // male, female, unknown

    private LocalDate birthday;

    @Size(max = 100, message = "地区长度不能超过100个字符")
    private String region;
}
