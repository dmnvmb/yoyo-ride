package com.netcar.controller;

import com.netcar.common.Result;
import com.netcar.common.Roles;
import com.netcar.service.PresenceService;
import com.netcar.task.OrderTimeoutTask;
import com.netcar.util.DistributedLock;
import com.netcar.websocket.NotifyWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 框架能力观测接口：定时任务、缓存、WebSocket 的运行状态与手动触发
 *
 * <p>全部位于 /api/admin/**，由 AdminAuthInterceptor 强制校验 admin 角色。</p>
 */
@RestController
@RequestMapping("/api/admin")
public class TaskController {

    @Autowired
    private OrderTimeoutTask orderTimeoutTask;
    @Autowired
    private CacheManager cacheManager;
    @Autowired
    private NotifyWebSocketHandler notifier;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private PresenceService presence;

    @Value("${netcar.task.timeout-minutes:15}")
    private int timeoutMinutes;

    @Value("${netcar.task.fixed-delay:60000}")
    private long fixedDelay;

    /** 手动触发一次超时取消，便于验证定时任务逻辑 */
    @PostMapping("/task/trigger-timeout")
    public Result<Map<String, Object>> triggerTimeout() {
        Roles.requireAdmin();
        int n = orderTimeoutTask.cancelTimeoutOrders();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("canceled", n);
        m.put("timeoutMinutes", timeoutMinutes);
        m.put("fixedDelayMs", fixedDelay);
        return Result.ok(m);
    }

    /** 查看 Spring Cache 当前缓存内容 */
    @GetMapping("/cache/info")
    public Result<Map<String, Object>> cacheInfo() {
        Roles.requireAdmin();
        Map<String, Object> m = new LinkedHashMap<>();
        for (String name : cacheManager.getCacheNames()) {
            Cache c = cacheManager.getCache(name);
            Map<String, Object> item = new LinkedHashMap<>();
            Object nativeCache = c == null ? null : c.getNativeCache();
            item.put("type", nativeCache == null ? "unknown" : nativeCache.getClass().getSimpleName());
            item.put("entries", nativeCache instanceof Map ? ((Map<?, ?>) nativeCache).size() : -1);
            m.put(name, item);
        }
        return Result.ok(m);
    }

    /** 框架运行态总览：缓存后端、分布式锁后端、Redis 在线状态视图 */
    @GetMapping("/framework/overview")
    public Result<Map<String, Object>> frameworkOverview() {
        Roles.requireAdmin();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("cacheManager", cacheManager.getClass().getSimpleName());
        m.put("cacheNames", cacheManager.getCacheNames());
        m.put("lockBackend", distributedLock.backend());
        m.put("presenceBackend", presence.backend());
        m.put("redisConnected", presence.ping());
        m.put("onlineDrivers", presence.onlineDriverCount());
        m.put("onlineDriverKeys", presence.onlineDrivers());
        return Result.ok(m);
    }

    /** 分布式锁互斥性自检：同一 key 连续加锁，第二次必须失败，验证后才释放 */
    @PostMapping("/framework/lock-probe")
    public Result<Map<String, Object>> lockProbe() {
        Roles.requireAdmin();
        String key = "lock:probe:framework";
        String first = distributedLock.tryLock(key, 5);
        String second = distributedLock.tryLock(key, 5);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("backend", distributedLock.backend());
        m.put("firstAcquired", first != null);
        m.put("secondRejected", second == null);
        distributedLock.unlock(key, first);
        String third = distributedLock.tryLock(key, 5);
        m.put("reacquiredAfterUnlock", third != null);
        distributedLock.unlock(key, third);
        return Result.ok(m);
    }

    /** 查看 WebSocket 在线会话 */
    @GetMapping("/ws/online")
    public Result<Map<String, Object>> wsOnline() {
        Roles.requireAdmin();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("count", notifier.onlineCount());
        m.put("keys", notifier.onlineKeys());
        return Result.ok(m);
    }

    /** 手动推送一条消息，用于联调前端订阅 */
    @PostMapping("/ws/push")
    public Result<Map<String, Object>> push(@RequestBody Map<String, Object> body) {
        Roles.requireAdmin();
        String role = String.valueOf(body.getOrDefault("role", "driver"));
        String content = String.valueOf(body.getOrDefault("content", "测试通知"));
        Object uid = body.get("uid");
        int n = uid == null
                ? notifier.broadcastRole(role, "TEST", content)
                : notifier.push(role, Integer.valueOf(uid.toString()), "TEST", content);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("delivered", n);
        return Result.ok(m);
    }
}
