package com.tutorhub.security;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 当前登录用户上下文（含角色）
 */
@Data
@AllArgsConstructor
public class UserContext {

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_PARENT = "PARENT";

    private Long userId;

    /** ADMIN 管理员 / PARENT 家长 */
    private String role;

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }
}
