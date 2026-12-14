# 悠悠网约车（YoYo Ride）· 平台的设计与实现

一个面向课程设计的完整网约车平台，包含**乘客端、司机端、管理后台**三套界面和一套 Spring Boot 后端接口，
数据库使用 MySQL。系统可真实跑通「叫车 → 接单 → 行程 → 结算 → 评价」的完整业务闭环。

> 本项目为课程设计独立开发作品，计价、地图、支付均为简化实现，未接入真实地图与支付渠道。

## 项目规模

| 项 | 数据 |
| --- | --- |
| 后端 | Spring Boot 2.7.18 + MyBatis 注解 SQL + Spring AOP，Maven 多模块（parent / common / server），58 个 Java 主文件 |
| 前端 | Vue 3 + Vite + Element Plus + ECharts，乘客 / 司机 / 管理员三端 |
| 代码量 | 前后端与测试合计约 9,500 行源码 |
| 数据库 | MySQL 8.0，10 张业务表 |
| 接口 | 8 个 Controller、10 个 Mapper，Knife4j 在线文档收录 53 个接口 |
| 框架依赖 | Maven 依赖 22 项（多模块合计），fat jar 内 130 个第三方 jar |
| 测试 | 6 个测试类 / 17 个单元测试，25 项框架与集成链路实测 |

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 前端 | Vue 3 + Vite + Element Plus + ECharts + Axios + 原生 WebSocket |
| 后端核心 | Spring Boot 2.7.18 + Spring MVC + MyBatis + Spring AOP + Spring Task / Cache / Validation |
| 数据与安全 | MySQL 8.0 + Druid + PageHelper + Redis（Spring Data Redis / RedisCacheManager）+ JWT + Bean Validation |
| 实时与集成 | Spring WebSocket + Spring Cache + 分布式锁 + Knife4j + Apache POI |
| 第三方服务 | 阿里云 OSS SDK + 微信支付 APIv3 SDK + Apache HttpClient（微信登录 code2session） |
| 工程与部署 | Maven 多模块 + Nginx 反向代理 + Docker Compose |
| 测试 | JUnit 5 + Mockito + Spring Test（17 个单元测试） |
| 运行环境 | JDK 21、Node.js 22、Maven、MySQL 8、Redis 7（可选） |

## 框架整合（每项都有真实调用点）

| 框架 | 依赖 | 项目中的落地位置 |
| --- | --- | --- |
| Spring Task | Spring Boot 内置 | `@EnableScheduling` + `OrderTimeoutTask`：每 60 秒扫描待接单超过 15 分钟的订单，带状态条件 UPDATE 保证幂等，取消后 WebSocket 通知乘客 |
| PageHelper | `pagehelper-spring-boot-starter` 1.4.7 | 后台订单分页：`PageHelper.startPage` + `pageAllByHelper` + `PageInfo` 取总数，保持原有 `PageResult` 返回结构 |
| Spring WebSocket | `spring-boot-starter-websocket` | `/ws/notify` 握手解析 role/uid 分组；下单广播 `NEW_ORDER` 给在线司机，接单/行程/取消/超时定向推送给乘客或司机；前端 `ConsoleLayout.vue` 用 `ElNotification` 订阅，Vite 配 `/ws` 代理 |
| Spring Cache | `spring-boot-starter-cache` | `@EnableCaching` + `@Cacheable` 缓存公开车型与公告，管理端 6 个写接口用 `@CacheEvict` 失效；默认 `ConcurrentMapCacheManager`，`redis` profile 下切 `RedisCacheManager`（TTL 10 分钟、不缓存 null 防穿透） |
| Redis + 分布式锁 | `spring-boot-starter-data-redis` | `DistributedLock` 用 SETNX + 过期时间、Lua 脚本保证「谁加锁谁解锁」，用于下单防重复提交与接单防并发抢单；`PresenceService` 用 Redis Set 维护跨实例在线司机；`RedisConfig` 自定义 Jackson 序列化；未启用 Redis 时自动降级进程内实现 |
| 阿里云 OSS | `aliyun-sdk-oss` 3.10.2 | `OssUploader` 用 `OSSClientBuilder` 上传行程凭证/证件图，未配置密钥时写本地 `upload/` 并返回同一形式的 URL |
| 微信支付 / 登录 | `wechatpay-apache-httpclient` 0.4.8 | `WeChatPayUtil` 用官方 SDK 的 `WechatPayHttpClientBuilder` 构造带商户签名的客户端发起 JSAPI 下单；`WechatLoginClient` 经 `HttpClientUtil` 调 code2session；无凭证时本地模拟，接口语义一致 |
| Druid | `druid-spring-boot-starter` 1.2.1 | 替换默认连接池，开启 SQL 监控与慢 SQL 日志，`/druid/index.html` 监控页 |
| Bean Validation | `spring-boot-starter-validation` | `CreateOrderDTO` 用 `@NotBlank/@NotNull/@DecimalMin/@DecimalMax` 声明式校验，`GlobalExceptionHandler` 统一转 400 友好提示 |
| Maven 多模块 | `netcar-parent` | 父 pom 统一 11 个第三方依赖版本，`netcar-common` 放通用层与 SDK 封装，`netcar-server` 放业务层；父工程管理版本、子模块只声明 artifactId |
| Nginx + Docker | `deploy/` | Nginx 反向代理 `/api/` 与 `/ws/`（含 Upgrade 头）、静态托管前端；Docker Compose 编排 MySQL / Redis / backend / nginx 四服务 |
| JUnit 5 + Mockito | `spring-boot-starter-test` | 6 个测试类 / 17 个用例：计价与夜间系数、里程时长、AOP 切面、JWT、Roles 越权、WebSocket 处理器、分布式锁互斥性 |

启动类上有 `@EnableScheduling` / `@EnableCaching`，WebSocket 由 `WebSocketConfig` 的 `@EnableWebSocket` 开启，
所有框架均为**实际参与运行**，而非只在 pom 中声明；每项都配有可观测接口
（`/api/admin/framework/overview`、`/api/admin/framework/lock-probe`、`/api/admin/integration/status`）。

## 缓存与一致性设计

- **两级降级**：`netcar.redis.enabled` 一个开关同时控制 Spring Cache 后端、分布式锁后端与在线状态后端；
  课程环境不开 Redis 也能跑通全链路，容器环境加 `--spring.profiles.active=redis` 即切为真实 Redis，业务代码零改动。
- **并发幂等**：下单按 `lock:order:create:{passengerId}` 加锁挡重复提交，接单按 `lock:order:accept:{orderId}` 加锁，
  并与 `UPDATE ... WHERE status = ?` 的条件更新形成双保险，避免两个司机同时接单成功。
- **缓存一致性**：车型、公告读多写少，用 `@Cacheable` 缓存，管理端 6 个写接口统一 `@CacheEvict(allEntries = true)`；
  Redis 模式下设 10 分钟 TTL 且不缓存 null，防止缓存穿透与脏数据长期驻留。

## 核心设计与技术难点

- **双拦截器鉴权与越权防护**：`AdminAuthInterceptor` 与 `AuthInterceptor` 分别接管 `/api/admin/**` 与其余 `/api/**`；
  管理端在 JWT 验票之外强制校验 admin 角色。`TokenContext`（ThreadLocal）在请求线程内暂存身份，
  `Roles.require(...)` 在接口入口再次校验，订单详情额外校验归属，隔离乘客 / 司机 / 管理员三类接口。
- **AOP 公共字段自动填充**：自定义 `@AutoFill(INSERT / UPDATE)` 注解与 `AutoFillAspect` 切面，
  在 Mapper 写入前通过反射把 `createTime` / `updateTime` 填入实体参数，消除各业务方法里的重复赋值。
- **订单状态机与计价**：接单使用带条件的 `UPDATE ... WHERE status = ...`，保证并发下只有一个司机接单成功；
  行程中禁止取消，取消时校验受影响行数避免状态漂移；计价按车型起步价、里程、时长与夜间系数计算。
- **结算分账**：行程结束时按平台抽成 20% 生成司机入账流水，司机收益页、钱包余额、管理端营业额三处口径一致
  （均以已支付订单 / 实际入账流水统计）。
- **实时消息定向投递**：`NotifyWebSocketHandler` 以 `role:uid` 维护会话集合，只向目标角色/用户推送，
  不做全量广播以免泄露他人订单信息；断线自动重连，发送失败自动剔除失效会话。
- **报表与接口文档**：ECharts 数据看板 + Apache POI 导出三工作表 Excel（运营概览、近 14 日趋势、司机排行）；
  Knife4j 提供 `/doc.html` 在线接口文档。
- **统一异常与业务约束**：`GlobalExceptionHandler` 把业务异常、校验异常转为友好提示，其它异常统一返回通用信息，
  不向前端回显 SQL；评分范围 1–5、充值上限与充值事务均做了边界校验。
- **第三方服务隔离**：OSS、微信登录、微信支付、HttpClient 全部收敛在 `netcar-common` 的封装类里，
  业务代码只依赖统一接口；本地模拟与云上真实调用通过配置切换，便于演示也便于生产替换。
- **工程化**：Maven 多模块 + 父 pom 版本管理、Nginx 反向代理与 WebSocket 升级配置、Docker Compose 四服务编排、
  一键启停脚本、演示数据与接口冒烟测试脚本，本地约 3 分钟可完成部署。

## 目录结构

```
yoyo-ride/
├── backend/                     # Maven 多模块后端（端口 8899）
│   ├── pom.xml                  # 父 pom：modules + dependencyManagement 统一版本
│   ├── netcar-common/           # 通用模块：Result / 异常 / 上下文、注解、工具类、SDK 封装
│   │   ├── pom.xml
│   │   └── src/main/java/com/netcar/
│   │       ├── common/          # 统一返回、分页、全局异常、角色校验、TokenContext
│   │       ├── annotation/      # @AutoFill 注解、OperationType 枚举
│   │       ├── util/            # JWT、MD5、DistributedLock、HttpClientUtil、
│   │       │                   # OssUploader、WeChatPayUtil、WechatLoginClient
│   │       └── config/          # OssProperties、RedisConfig（条件装配）
│   ├── netcar-server/           # 业务模块（源码挂载 ../src，产物输出 ../target）
│   │   └── pom.xml              # spring-boot-maven-plugin 打 fat jar → target/netcar.jar
│   └── src/
│       ├── main/java/com/netcar/
│       │   ├── aspect/          # AutoFillAspect 公共字段自动填充切面
│       │   ├── controller/      # Auth / Public / Order / Driver / Admin / Report / Task / Integration
│       │   ├── dto/             # CreateOrderDTO 声明式校验入参
│       │   ├── service/         # 登录认证、计价订单状态机、PresenceService 在线状态
│       │   ├── mapper/          # 数据访问层（MyBatis 注解 SQL）
│       │   ├── entity/          # 实体类（对应 10 张数据表）
│       │   ├── config/          # 双拦截器、CORS、Knife4j、WebSocketConfig
│       │   ├── task/            # OrderTimeoutTask 定时任务
│       │   └── websocket/       # NotifyWebSocketHandler 实时推送
│       ├── main/resources/      # application.yml + application-redis.yml（Redis profile）
│       └── test/java/com/netcar/ # 6 个 JUnit 5 测试类
├── frontend/                   # Vue 3 前端（端口 5173）
│   └── src/
│       ├── views/passenger/     # 乘客端页面
│       ├── views/driver/       # 司机端页面
│       ├── views/admin/        # 管理后台页面（含 Excel 报表导出）
│       ├── components/         # 地图组件、ECharts 图表组件
│       ├── layouts/            # 后台整体布局（WebSocket 订阅在此）
│       └── api/                # Axios 封装
├── deploy/                    # 部署：nginx.conf / Dockerfile / docker-compose.yml / README.md
├── sql/                        # 建库建表、演示数据、重建与冒烟测试脚本
├── docs/figs/                  # 架构图、流程图、用例图、类图、E-R 图
├── screenshots/                # 系统界面截图
├── start-all.bat / 一键启动.bat  # 一键启停
└── 启动说明.txt                # 部署步骤与常见问题
```

## 快速启动

1. **准备数据库**：本机安装并启动 MySQL，执行 `sql/reset.bat` 一键建库、建表、导入演示数据
   （默认账号 `root / 1234`，可在 `backend/src/main/resources/application.yml` 修改）。
2. **启动后端**：`backend/` 下执行 `mvn -DskipTests package`（父 pom 自动构建 common + server 两个模块），
   再 `java -jar target/netcar.jar`；也可运行 `start-backend.bat`，服务端口 `8899`。
3. **启动前端**：`frontend/` 下执行 `npm install && npm run dev`，访问 `http://localhost:5173`。
4. 也可直接运行 `start-all.bat`：自动检测 MySQL、启动后端与前端并打开浏览器。
5. 接口文档 `http://localhost:8899/doc.html`；Druid 监控页 `http://localhost:8899/druid/index.html`
   （`admin / admin123`）；管理端「数据看板」点击"导出 Excel 报表"可下载运营报表。
6. 单元测试：`backend/` 下执行 `mvn test`（6 个测试类 / 17 个用例）。
7. **启用 Redis**（可选）：起 Redis 后加 `--spring.profiles.active=redis`，缓存、分布式锁、
   在线司机状态即切换为 Redis 实现；容器化部署见 `deploy/README.md`，`docker compose up -d --build` 一键编排。

演示账号（三个角色密码均为 `123456`，登录页可一键填充）：

| 角色 | 账号 |
| --- | --- |
| 乘客 | 13800000001 |
| 司机 | 13700000001 |
| 管理员 | admin |

## 测试与缺陷修复

- **单元测试**：`mvn test` 共 6 个测试类 / 17 个用例全部通过，覆盖计价（含夜间系数）、里程与时长估算、
  AOP 切面反射填充、JWT 签发解析、Roles 越权、WebSocket 会话管理与分布式锁互斥性/解锁后可重入。
- **功能测试**：编写 12 条功能测试用例覆盖三角色主要流程，三角色逐页实测验收 19 个路由。
- **框架能力实测**：17 项检查全通过 —— PageHelper 分页（total/rows/page/size）、Spring Cache 缓存与
  `@CacheEvict` 失效、Bean Validation 空值与坐标越界返回 400、Druid 监控页、WebSocket 握手/定向推送/
  下单广播（含 Vite 代理链路）、Spring Task 超时自动取消且库内状态与取消原因正确，
  并回归越权 403、POI 导出与 53 个接口文档。
- **集成链路实测**：另 8 项全通过 —— 框架运行态总览（缓存管理器/锁后端/在线状态后端/Redis 连通性）、
  分布式锁互斥性自检、OSS 与本地上传、微信 code2session、微信预支付，覆盖第三方服务的降级路径。
- **缺陷记录**：过程中定位并修复 9 项缺陷，包括司机列表 `GROUP BY` 与 `ONLY_FULL_GROUP_BY` 冲突、横向越权、
  行程中可取消、司机收益与营业额统计口径不一致、订单号重复、评分越界、充值非事务、异常回显 SQL 等。

## 界面截图

| 登录 | 乘客叫车 | 司机大厅 |
| --- | --- | --- |
| ![登录](screenshots/0-login.png) | ![乘客叫车](screenshots/p1-ride.png) | ![司机大厅](screenshots/d1-hall.png) |

| 管理后台 | 司机收益 | 乘客钱包 |
| --- | --- | --- |
| ![管理后台](screenshots/a1-dashboard.png) | ![司机收益](screenshots/d3-income.png) | ![乘客钱包](screenshots/p3-wallet.png) |

## 说明

- 本项目用于课程设计与学习交流；密码摘要未加盐、10 张表未建外键约束，属于课程范围内的简化。
- Redis、OSS、微信登录/支付均提供「本地降级 / 云上真实」双路径，默认配置无需任何外部账号即可运行；
  切换方式见 `deploy/README.md`。
- `target/`、`node_modules/`、`upload/`、构建产物与课程设计文档未纳入版本管理。
