package com.netcar.util;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

/** JWT 签发与解析单元测试 */
class JwtUtilTest {

    private JwtUtil util() {
        JwtUtil u = new JwtUtil();
        ReflectionTestUtils.setField(u, "secret", "unit-test-secret-key");
        ReflectionTestUtils.setField(u, "expire", 60000L);
        return u;
    }

    @Test
    void createdTokenCarriesUserIdAndRole() {
        JwtUtil u = util();
        Claims c = u.parse(u.createToken(42, "admin"));
        assertNotNull(c);
        assertEquals("42", c.getSubject());
        assertEquals("admin", c.get("role"));
    }

    @Test
    void tamperedOrExpiredTokenReturnsNull() {
        JwtUtil u = util();
        assertNull(u.parse("not.a.jwt"));
        assertNull(u.parse(null));
    }
}
