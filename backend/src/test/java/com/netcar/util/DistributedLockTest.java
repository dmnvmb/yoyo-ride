package com.netcar.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** 分布式锁本地降级路径的单元测试（不启动 Spring 容器 / 不依赖 Redis） */
class DistributedLockTest {

    @Test
    void sameKeyIsMutuallyExclusive() {
        DistributedLock lock = new DistributedLock();
        String first = lock.tryLock("lock:test:1", 5);
        assertNotNull(first);
        assertNull(lock.tryLock("lock:test:1", 5));
        assertEquals("local", lock.backend());
        lock.unlock("lock:test:1", first);
    }

    @Test
    void unlockRequiresMatchingToken() {
        DistributedLock lock = new DistributedLock();
        String first = lock.tryLock("lock:test:2", 5);
        assertNotNull(first);
        lock.unlock("lock:test:2", "wrong-token");
        assertNull(lock.tryLock("lock:test:2", 5), "错误令牌不能解锁");
        lock.unlock("lock:test:2", first);
        assertNotNull(lock.tryLock("lock:test:2", 5), "正确令牌解锁后可重新加锁");
    }
}
