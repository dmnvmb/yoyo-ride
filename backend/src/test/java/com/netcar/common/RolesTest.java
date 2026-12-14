package com.netcar.common;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** 角色校验与 ThreadLocal 上下文单元测试 */
class RolesTest {

    @AfterEach
    void clear() {
        TokenContext.clear();
    }

    @Test
    void matchingRolePasses() {
        TokenContext.set(7, "driver");
        assertDoesNotThrow(Roles::requireDriver);
        assertTrue(Roles.isDriver());
        assertFalse(Roles.isAdmin());
        assertEquals(Integer.valueOf(7), TokenContext.getUserId());
    }

    @Test
    void mismatchingRoleThrows403() {
        TokenContext.set(7, "passenger");
        BizException e = assertThrows(BizException.class, Roles::requireDriver);
        assertEquals(403, e.getCode());
    }

    @Test
    void clearRemovesContext() {
        TokenContext.set(7, "admin");
        TokenContext.clear();
        assertNull(TokenContext.getRole());
        assertNull(TokenContext.getUserId());
        assertThrows(BizException.class, Roles::requireAdmin);
    }
}
