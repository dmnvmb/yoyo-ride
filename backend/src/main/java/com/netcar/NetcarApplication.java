package com.netcar;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 网约车平台启动类
 *
 * <p>开启 Spring Task 定时任务与 Spring Cache 缓存抽象；WebSocket 由
 * {@code com.netcar.config.WebSocketConfig} 中的 @EnableWebSocket 开启。</p>
 */
@SpringBootApplication
@MapperScan("com.netcar.mapper")
@EnableScheduling
@EnableCaching
public class NetcarApplication {

    public static void main(String[] args) {
        SpringApplication.run(NetcarApplication.class, args);
        System.out.println("====== 网约车平台服务已启动: http://localhost:8899 ======");
    }
}
