package com.netcar.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 在线司机状态：Redis Set 记录 {@code role:uid}，支持多实例共享与在线数统计。
 *
 * <p>WebSocket 会话本身只能由持有连接的实例推送，这里用 Redis 做「在线状态」的
 * 跨实例视图，与 {@link com.netcar.websocket.NotifyWebSocketHandler} 的本地会话表互补。
 * 未启用 Redis 时退化到进程内 Set，接口语义一致。</p>
 */
@Service
public class PresenceService {

    private static final Logger log = LoggerFactory.getLogger(PresenceService.class);
    private static final String DRIVER_KEY = "netcar:presence:driver";

    private final Set<String> localDrivers = ConcurrentHashMap.newKeySet();

    @Value("${netcar.redis.enabled:false}")
    private boolean redisEnabled;

    @Autowired(required = false)
    private StringRedisTemplate stringRedisTemplate;

    public void online(String key) {
        if (key == null) {
            return;
        }
        if (useRedis()) {
            try {
                stringRedisTemplate.opsForSet().add(DRIVER_KEY, key);
                return;
            } catch (Exception e) {
                log.warn("Redis 记录在线状态异常，降级本地: {}", e.getMessage());
            }
        }
        if (key.startsWith("driver:")) {
            localDrivers.add(key);
        }
    }

    public void offline(String key) {
        if (key == null) {
            return;
        }
        if (useRedis()) {
            try {
                stringRedisTemplate.opsForSet().remove(DRIVER_KEY, key);
                return;
            } catch (Exception e) {
                log.warn("Redis 移除在线状态异常，降级本地: {}", e.getMessage());
            }
        }
        localDrivers.remove(key);
    }

    public long onlineDriverCount() {
        if (useRedis()) {
            try {
                Long size = stringRedisTemplate.opsForSet().size(DRIVER_KEY);
                return size == null ? 0 : size;
            } catch (Exception e) {
                log.warn("Redis 统计在线数异常，降级本地: {}", e.getMessage());
            }
        }
        return localDrivers.size();
    }

    public Set<String> onlineDrivers() {
        if (useRedis()) {
            try {
                Set<String> members = stringRedisTemplate.opsForSet().members(DRIVER_KEY);
                return members == null ? Collections.emptySet() : members;
            } catch (Exception e) {
                log.warn("Redis 读取在线列表异常，降级本地: {}", e.getMessage());
            }
        }
        return Collections.unmodifiableSet(localDrivers);
    }

    /** 探测 Redis 是否真实连通，供框架观测接口使用 */
    public boolean ping() {
        if (!useRedis()) {
            return false;
        }
        try {
            stringRedisTemplate.hasKey(DRIVER_KEY);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String backend() {
        return useRedis() ? "redis" : "local";
    }

    private boolean useRedis() {
        return redisEnabled && stringRedisTemplate != null;
    }
}
