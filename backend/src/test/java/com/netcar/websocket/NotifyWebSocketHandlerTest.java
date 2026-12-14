package com.netcar.websocket;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** WebSocket 推送处理器单元测试（不建立真实连接） */
class NotifyWebSocketHandlerTest {

    @Test
    void freshHandlerHasNoSessions() {
        NotifyWebSocketHandler h = new NotifyWebSocketHandler();
        assertEquals(0, h.onlineCount());
        assertTrue(h.onlineKeys().isEmpty());
    }

    @Test
    void pushWithoutSessionIsNoop() {
        NotifyWebSocketHandler h = new NotifyWebSocketHandler();
        assertEquals(0, h.push("passenger", 1, "ORDER_ACCEPTED", "已接单"));
        assertEquals(0, h.broadcastRole("driver", "NEW_ORDER", "新订单"));
    }
}
