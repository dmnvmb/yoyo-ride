package com.netcar.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 分布式锁：Redis SETNX + 过期时间，Lua 脚本保证「谁加锁谁解锁」。
 *
 * <p>用于下单防重复提交与接单防并发抢单，配合 Mapper 的条件 UPDATE 形成双保险。
 * 当 {@code netcar.redis.enabled=false}（本机课程演示环境）时退回进程内
 * {@link ConcurrentHashMap} 实现，接口与语义保持一致，便于无 Redis 环境下复现与测试。</p>
 */
@Component
public class DistributedLock {

    private static final Logger log = LoggerFactory.getLogger(DistributedLock.class);

    private static final DefaultRedisScript<Long> UNLOCK_SCRIPT = new DefaultRedisScript<>(
            "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end",
            Long.class);

    /** 本地降级：key -> (token, 过期时间戳) */
    private final ConcurrentHashMap<String, LocalEntry> localLocks = new ConcurrentHashMap<>();

    @Value("${netcar.redis.enabled:false}")
    private boolean redisEnabled;

    @Autowired(required = false)
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 尝试加锁。
     *
     * @return 成功返回锁令牌，失败返回 null；调用方必须在 finally 中用令牌解锁
     */
    public String tryLock(String key, long ttlSeconds) {
        String token = UUID.randomUUID().toString().replace("-", "");
        if (useRedis()) {
            try {
                Boolean ok = stringRedisTemplate.opsForValue()
                        .setIfAbsent(key, token, ttlSeconds, TimeUnit.SECONDS);
                return Boolean.TRUE.equals(ok) ? token : null;
            } catch (Exception e) {
                log.warn("Redis 加锁异常，降级为进程内锁: {}", e.getMessage());
                return localTryLock(key, token, ttlSeconds);
            }
        }
        return localTryLock(key, token, ttlSeconds);
    }

    /** 只有持有令牌的线程/请求能释放锁，避免误删他人的锁 */
    public void unlock(String key, String token) {
        if (key == null || token == null) {
            return;
        }
        if (useRedis()) {
            try {
                stringRedisTemplate.execute(UNLOCK_SCRIPT, Collections.singletonList(key), token);
                return;
            } catch (Exception e) {
                log.warn("Redis 解锁异常，尝试本地降级: {}", e.getMessage());
            }
        }
        LocalEntry entry = localLocks.get(key);
        if (entry != null && entry.token.equals(token)) {
            localLocks.remove(key, entry);
        }
    }

    /** 当前生效的锁后端，供框架观测接口输出 */
    public String backend() {
        return useRedis() ? "redis" : "local";
    }

    private boolean useRedis() {
        return redisEnabled && stringRedisTemplate != null;
    }

    private String localTryLock(String key, String token, long ttlSeconds) {
        long expireAt = System.currentTimeMillis() + ttlSeconds * 1000;
        LocalEntry entry = new LocalEntry(token, expireAt);
        LocalEntry old = localLocks.putIfAbsent(key, entry);
        if (old == null) {
            return token;
        }
        // 已过期则抢占并重建，防止异常情况下锁永久残留
        if (old.expireAt < System.currentTimeMillis() && localLocks.replace(key, old, entry)) {
            return token;
        }
        return null;
    }

    private static final class LocalEntry {
        final String token;
        final long expireAt;

        LocalEntry(String token, long expireAt) {
            this.token = token;
            this.expireAt = expireAt;
        }
    }
}
