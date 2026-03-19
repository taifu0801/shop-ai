package com.shop.ai.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 登录响应数据传输对象
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@Data
public class LoginResponseDTO {

    private String token;

    private UserDTO user;

    private long expiresIn;

    private LocalDateTime loginTime;

    private String message;

    public LoginResponseDTO() {
        this.loginTime = LocalDateTime.now();
    }
}