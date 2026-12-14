package com.netcar.common;

/**
 * 角色校验工具：控制器入口处统一调用，防止越权访问他人接口
 */
public class Roles {

    public static final String PASSENGER = "passenger";
    public static final String DRIVER = "driver";
    public static final String ADMIN = "admin";

    private Roles() {
    }

    public static boolean isPassenger() {
        return PASSENGER.equals(TokenContext.getRole());
    }

    public static boolean isDriver() {
        return DRIVER.equals(TokenContext.getRole());
    }

    public static boolean isAdmin() {
        return ADMIN.equals(TokenContext.getRole());
    }

    public static void requirePassenger() {
        if (!isPassenger()) {
            throw new BizException(403, "无访问权限");
        }
    }

    public static void requireDriver() {
        if (!isDriver()) {
            throw new BizException(403, "无访问权限");
        }
    }

    public static void requireAdmin() {
        if (!isAdmin()) {
            throw new BizException(403, "无访问权限");
        }
    }
}
