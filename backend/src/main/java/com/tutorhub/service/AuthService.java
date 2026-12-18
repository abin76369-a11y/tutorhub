package com.tutorhub.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tutorhub.common.ResultCode;
import com.tutorhub.dto.AuthResponse;
import com.tutorhub.dto.LoginRequest;
import com.tutorhub.dto.RegisterRequest;
import com.tutorhub.entity.AdminUser;
import com.tutorhub.entity.ParentUser;
import com.tutorhub.exception.BusinessException;
import com.tutorhub.mapper.AdminUserMapper;
import com.tutorhub.mapper.ParentUserMapper;
import com.tutorhub.security.JwtUtil;
import com.tutorhub.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 认证服务：管理员/家长统一登录 + 家长注册
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AdminUserMapper adminUserMapper;
    private final ParentUserMapper parentUserMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder;

    /** 统一登录：先查管理员表，再查家长表 */
    public AuthResponse login(LoginRequest req) {
        AdminUser admin = adminUserMapper.selectOne(
                new LambdaQueryWrapper<AdminUser>().eq(AdminUser::getUsername, req.getUsername()));
        if (admin != null) {
            if (!passwordEncoder.matches(req.getPassword(), admin.getPassword())) {
                throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "用户名或密码错误");
            }
            return build(admin.getId(), admin.getNickname(), UserContext.ROLE_ADMIN);
        }

        ParentUser parent = parentUserMapper.selectOne(
                new LambdaQueryWrapper<ParentUser>().eq(ParentUser::getUsername, req.getUsername()));
        if (parent == null || !passwordEncoder.matches(req.getPassword(), parent.getPassword())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "用户名或密码错误");
        }
        // 记录最近登录时间
        parent.setLastLoginAt(LocalDateTime.now());
        parentUserMapper.updateById(parent);
        return build(parent.getId(), parent.getNickname(), UserContext.ROLE_PARENT);
    }

    /** 家长注册（注册成功即登录） */
    public AuthResponse register(RegisterRequest req) {
        String username = req.getUsername() == null ? "" : req.getUsername().trim();
        if (!username.matches("1\\d{10}")) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "请输入 11 位手机号");
        }
        Long count = parentUserMapper.selectCount(
                new LambdaQueryWrapper<ParentUser>().eq(ParentUser::getUsername, username));
        if (count > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "该手机号已注册，请直接登录");
        }
        ParentUser user = new ParentUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setNickname(StringUtils.hasText(req.getNickname()) ? req.getNickname() : username);
        user.setCreatedAt(LocalDateTime.now());
        parentUserMapper.insert(user);
        return build(user.getId(), user.getNickname(), UserContext.ROLE_PARENT);
    }

    /** 当前登录者昵称（/api/auth/me） */
    public String nickname(Long userId, boolean isAdmin) {
        if (isAdmin) {
            AdminUser u = adminUserMapper.selectById(userId);
            return u == null ? "管理员" : u.getNickname();
        }
        ParentUser u = parentUserMapper.selectById(userId);
        return u == null ? "家长" : u.getNickname();
    }

    private AuthResponse build(Long userId, String nickname, String role) {
        AuthResponse resp = new AuthResponse();
        resp.setNickname(nickname);
        resp.setRole(role);
        resp.setToken(jwtUtil.generateAccessToken(userId, role));
        return resp;
    }
}
