package com.chat;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;

import java.io.IOException;

@Slf4j
@SpringBootApplication
public class ChatApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChatApplication.class, args);
    }
    
    /**
     * 注册CORS过滤器
     */
    @Bean
    public FilterRegistrationBean<Filter> corsFilter() {
        FilterRegistrationBean<Filter> registrationBean = new FilterRegistrationBean<>();
        
        registrationBean.setFilter(new Filter() {
            @Override
            public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
                    throws IOException, ServletException {
                
                HttpServletResponse response = (HttpServletResponse) res;
                HttpServletRequest request = (HttpServletRequest) req;
                
                String requestURI = request.getRequestURI();
                String origin = request.getHeader("Origin");
                log.info("✅ CORS Filter - URI: {}, Origin: {}, Method: {}", 
                        requestURI, origin, request.getMethod());
                
                // 设置CORS响应头
                String allowOrigin = origin != null ? origin : "*";
                response.setHeader("Access-Control-Allow-Origin", allowOrigin);
                response.setHeader("Access-Control-Allow-Credentials", "true");
                response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
                response.setHeader("Access-Control-Max-Age", "3600");
                response.setHeader("Access-Control-Allow-Headers", 
                        "Origin, X-Requested-With, Content-Type, Accept, Authorization");
                
                log.info("✅ CORS Headers set - Allow-Origin: {}", allowOrigin);
                
                // OPTIONS请求直接返回
                if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
                    response.setStatus(HttpServletResponse.SC_OK);
                    log.info("✅ OPTIONS request handled");
                    return;
                }
                
                chain.doFilter(req, res);
            }
        });
        
        registrationBean.addUrlPatterns("/*");
        registrationBean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        registrationBean.setName("corsFilter");
        
        log.info("✅ CORS Filter registered");
        
        return registrationBean;
    }

}
