package com.netcar.config;

import com.netcar.websocket.NotifyWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

/**
 * WebSocket 配置：注册实时通知端点并解析握手身份参数
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    @Autowired
    private NotifyWebSocketHandler notifyHandler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(notifyHandler, "/ws/notify")
                .addInterceptors(new IdentityHandshakeInterceptor())
                .setAllowedOrigins("*");
    }

    /** 从 query 参数读取 role / uid，写入 session attributes 供处理器分组 */
    private static class IdentityHandshakeInterceptor implements HandshakeInterceptor {
        @Override
        public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                      WebSocketHandler wsHandler, Map<String, Object> attributes) {
            String uri = request.getURI().getQuery();
            String role = param(uri, "role");
            String uid = param(uri, "uid");
            if (role == null || uid == null) {
                return false;
            }
            attributes.put("notifyKey", role + ":" + uid);
            return true;
        }

        @Override
        public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Exception exception) {
        }

        private String param(String query, String name) {
            if (query == null) {
                return null;
            }
            for (String pair : query.split("&")) {
                int i = pair.indexOf('=');
                if (i > 0 && name.equals(pair.substring(0, i))) {
                    return pair.substring(i + 1);
                }
            }
            return null;
        }
    }
}
