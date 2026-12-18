package com.tutorhub.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 家长用户（注册登录后只读浏览家长端）
 */
@Data
@TableName("parent_user")
public class ParentUser {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录账号（手机号） */
    private String username;

    /** BCrypt 加密后的密码 */
    private String password;

    private String nickname;

    private LocalDateTime createdAt;

    /** 最近登录时间 */
    private LocalDateTime lastLoginAt;
}
