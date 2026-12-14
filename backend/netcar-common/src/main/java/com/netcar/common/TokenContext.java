package com.netcar.common;

/**
 * 当前登录用户上下文（基于 ThreadLocal，随请求线程生命周期管理）
 */
public class TokenContext {

    private static final ThreadLocal<Integer> USER_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> ROLE = new ThreadLocal<>();

    public static void set(Integer userId, String role) {
        USER_ID.set(userId);
        ROLE.set(role);
    }

    public static Integer getUserId() {
        return USER_ID.get();
    }

    public static String getRole() {
        return ROLE.get();
    }

    public static void clear() {
        USER_ID.remove();
        ROLE.remove();
    }
}
