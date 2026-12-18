package com.tutorhub.security;

import com.tutorhub.common.ResultCode;
import com.tutorhub.exception.BusinessException;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录鉴权拦截器：
 * - @LoginRequired：任意已登录用户（管理员/家长）
 * - @AdminRequired：仅管理员
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    public AuthInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        boolean needLogin = hasAnnotation(handlerMethod, LoginRequired.class);
        boolean needAdmin = hasAnnotation(handlerMethod, AdminRequired.class);
        if (!needLogin && !needAdmin) {
            return true;
        }

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "未登录");
        }

        Claims claims = jwtUtil.parseAccessToken(header.substring("Bearer ".length()));
        Long userId = Long.valueOf(claims.getSubject());
        String role = claims.get("role", String.class);
        UserContextHolder.set(new UserContext(userId, role));

        if (needAdmin && !UserContext.ROLE_ADMIN.equals(role)) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "仅管理员可操作");
        }
        return true;
    }

    private boolean hasAnnotation(HandlerMethod handlerMethod, Class<? extends java.lang.annotation.Annotation> ann) {
        return handlerMethod.getMethodAnnotation(ann) != null
                || handlerMethod.getBeanType().isAnnotationPresent(ann);
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContextHolder.clear();
    }
}
