package com.tutorhub.security;

/**
 * 用户上下文 ThreadLocal 持有器
 */
public class UserContextHolder {

    private static final ThreadLocal<UserContext> HOLDER = new ThreadLocal<>();

    private UserContextHolder() {
    }

    public static void set(UserContext ctx) {
        HOLDER.set(ctx);
    }

    public static UserContext get() {
        return HOLDER.get();
    }

    public static Long getUserId() {
        UserContext ctx = HOLDER.get();
        return ctx == null ? null : ctx.getUserId();
    }

    public static boolean isAdmin() {
        UserContext ctx = HOLDER.get();
        return ctx != null && ctx.isAdmin();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
