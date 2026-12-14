package com.netcar;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 网约车平台启动类
 */
@SpringBootApplication
@MapperScan("com.netcar.mapper")
public class NetcarApplication {

    public static void main(String[] args) {
        SpringApplication.run(NetcarApplication.class, args);
        System.out.println("====== 网约车平台服务已启动: http://localhost:8899 ======");
    }
}
