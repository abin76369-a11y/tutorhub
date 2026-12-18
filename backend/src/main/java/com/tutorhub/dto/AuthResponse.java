package com.tutorhub.dto;

import lombok.Data;

/**
 * 认证响应
 */
@Data
public class AuthResponse {

    private String nickname;

    /** ADMIN 管理员 / PARENT 家长 */
    private String role;

    private String token;
}
