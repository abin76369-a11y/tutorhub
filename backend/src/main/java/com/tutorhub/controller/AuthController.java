package com.tutorhub.controller;

import com.tutorhub.common.R;
import com.tutorhub.dto.AuthResponse;
import com.tutorhub.dto.LoginRequest;
import com.tutorhub.dto.RegisterRequest;
import com.tutorhub.security.LoginRequired;
import com.tutorhub.security.UserContextHolder;
import com.tutorhub.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口：统一登录 + 家长注册
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /** 统一登录（管理员/家长），响应携带 role */
    @PostMapping("/login")
    public R<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        return R.ok(authService.login(req));
    }

    /** 家长注册（注册成功即返回 token） */
    @PostMapping("/register")
    public R<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        return R.ok(authService.register(req));
    }

    @LoginRequired
    @GetMapping("/me")
    public R<String> me() {
        return R.ok(authService.nickname(UserContextHolder.getUserId(), UserContextHolder.isAdmin()));
    }
}
