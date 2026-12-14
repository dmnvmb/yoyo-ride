package com.netcar.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.netcar.service.PresenceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * 实时消息推送处理器
 *
 * <p>前端登录后连接 {@code /ws/notify?role=xxx&uid=xxx}，握手参数写入 session attributes，
 * 这里以 role:uid 为键维护在线会话集合。订单状态变化时由 Service 调用 push / broadcastRole
 * 定向推送，避免全量广播带来的越权信息泄露。</p>
 */
@Component
public class NotifyWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(NotifyWebSocketHandler.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final Map<String, Set<WebSocketSession>> sessions = new ConcurrentHashMap<>();

    /** 在线状态跨实例视图（Redis Set，未启用 Redis 时本地降级）；单元测试直接 new 时可为 null */
    @Autowired(required = false)
    private PresenceService presence;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String key = keyOf(session);
        if (key == null) {
            closeQuietly(session);
            return;
        }
        sessions.computeIfAbsent(key, k -> new CopyOnWriteArraySet<>()).add(session);
        if (presence != null) {
            presence.online(key);
        }
        log.info("WebSocket 建立连接: {} (当前在线会话 {})", key, onlineCount());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        // 客户端心跳包，回复 pong 保持连接
        if ("ping".equalsIgnoreCase(message.getPayload())) {
            send(session, "{\"type\":\"PONG\"}");
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        remove(session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        remove(session);
    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }

    /** 定向推送：只发给指定角色的指定用户 */
    public int push(String role, Integer userId, String type, String content) {
        if (role == null || userId == null) {
            return 0;
        }
        return sendTo(role + ":" + userId, type, content);
    }

    /** 角色广播：例如新订单推送给所有在线司机 */
    public int broadcastRole(String role, String type, String content) {
        int n = 0;
        for (String key : sessions.keySet()) {
            if (key.startsWith(role + ":")) {
                n += sendTo(key, type, content);
            }
        }
        return n;
    }

    private int sendTo(String key, String type, String content) {
        Set<WebSocketSession> set = sessions.get(key);
        if (set == null || set.isEmpty()) {
            return 0;
        }
        String payload = buildMessage(type, content);
        int n = 0;
        for (WebSocketSession s : set) {
            if (s.isOpen() && send(s, payload)) {
                n++;
            } else {
                set.remove(s);
            }
        }
        return n;
    }

    private String buildMessage(String type, String content) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("type", type);
        m.put("content", content);
        m.put("timestamp", System.currentTimeMillis());
        try {
            return MAPPER.writeValueAsString(m);
        } catch (Exception e) {
            return "{\"type\":\"" + type + "\"}";
        }
    }

    private boolean send(WebSocketSession session, String payload) {
        try {
            synchronized (session) {
                session.sendMessage(new TextMessage(payload));
            }
            return true;
        } catch (IOException e) {
            log.warn("WebSocket 推送失败，移除会话: {}", e.getMessage());
            return false;
        }
    }

    private void remove(WebSocketSession session) {
        String key = keyOf(session);
        if (key == null) {
            return;
        }
        Set<WebSocketSession> set = sessions.get(key);
        if (set != null) {
            set.remove(session);
            if (set.isEmpty()) {
                sessions.remove(key);
                if (presence != null) {
                    presence.offline(key);
                }
            }
        }
    }

    private void closeQuietly(WebSocketSession session) {
        try {
            session.close();
        } catch (IOException ignored) {
        }
    }

    private String keyOf(WebSocketSession session) {
        Object key = session.getAttributes().get("notifyKey");
        return key == null ? null : key.toString();
    }

    public int onlineCount() {
        int n = 0;
        for (Set<WebSocketSession> set : sessions.values()) {
            n += set.size();
        }
        return n;
    }

    public Set<String> onlineKeys() {
        return Collections.unmodifiableSet(sessions.keySet());
    }
}
