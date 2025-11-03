package com.chat.config;

import org.springframework.context.annotation.Configuration;

/**
 * MyBatis Plus配置类
 * 注意: MyBatis Plus 3.5.10.1版本移除了PaginationInnerInterceptor
 * 使用手动分页方式（LIMIT/OFFSET）
 */
@Configuration
public class MybatisPlusConfig {
    // 使用手动分页，不需要配置分页插件
}
