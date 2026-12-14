# 悠悠网约车（YoYo Ride）· 平台的设计与实现

一个面向课程设计的完整网约车平台，包含**乘客端、司机端、管理后台**三套界面和一套 Spring Boot 后端接口，
数据库使用 MySQL。系统可真实跑通「叫车 → 接单 → 行程 → 结算 → 评价」的完整业务闭环。

> 本项目为课程设计独立开发作品，计价、地图、支付均为简化实现，未接入真实地图与支付渠道。

## 项目规模

| 项 | 数据 |
| --- | --- |
| 后端 | Spring Boot 2.7.18 + MyBatis 注解 SQL + Spring AOP，49 个 Java 主文件、5 个测试类 |
| 前端 | Vue 3 + Vite + Element Plus + ECharts，乘客 / 司机 / 管理员三端 |
| 代码量 | 前后端与测试合计约 7,800 行源码 |
| 数据库 | MySQL 8.0，10 张业务表 |
| 接口 | 7 个 Controller、10 个 Mapper，Knife4j 在线文档收录 47 个接口 |
| 框架依赖 | Maven 依赖 17 项， fat jar 内 103 个第三方 jar |

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 前端 | Vue 3 + Vite + Element Plus + ECharts + Axios + 原生 WebSocket |
| 后端核心 | Spring Boot 2.7.18 + Spring MVC + MyBatis + Spring AOP + Spring Task + Spring Cache |
| 数据与安全 | MySQL 8.0 + Druid 连接池 + PageHelper + JWT + Bean Validation |
| 实时与集成 | Spring WebSocket + Knife4j + Apache POI |
| 测试 | JUnit 5 + Mockito + Spring Test（15 个单元测试） |
| 运行环境 | JDK 21、Node.js 22、Maven |

## 框架整合（每项都有真实调用点）

| 框架 | 依赖 | 项目中的落地位置 |
| --- | --- | --- |
| Spring Task | Spring Boot 内置 | `@EnableScheduling` + `OrderTimeoutTask`：每 60 秒扫描待接单超过 15 分钟的订单，带状态条件 UPDATE 保证幂等，取消后 WebSocket 通知乘客 |
| PageHelper | `pagehelper-spring-boot-starter` 1.4.7 | 后台订单分页：`PageHelper.startPage` + `pageAllByHelper` + `PageInfo` 取总数，保持原有 `PageResult` 返回结构 |
| Spring WebSocket | `spring-boot-starter-websocket` | `/ws/notify` 握手解析 role/uid 分组；下单广播 `NEW_ORDER` 给在线司机，接单/行程/取消/超时定向推送给乘客或司机；前端 `ConsoleLayout.vue` 用 `ElNotification` 订阅，Vite 配 `/ws` 代理 |
| Spring Cache | `spring-boot-starter-cache` | `@EnableCaching` + `@Cacheable` 缓存公开车型与公告，管理端 6 个写接口用 `@CacheEvict` 失效；本地 `ConcurrentMapCacheManager`，无需外部缓存服务 |
| Druid | `druid-spring-boot-starter` 1.2.1 | 替换默认连接池，开启 SQL 监控与慢 SQL 日志，`/druid/index.html` 监控页 |
| Bean Validation | `spring-boot-starter-validation` | `CreateOrderDTO` 用 `@NotBlank/@NotNull/@DecimalMin/@DecimalMax` 声明式校验，`GlobalExceptionHandler` 统一转 400 友好提示 |
| JUnit 5 + Mockito | `spring-boot-starter-test` | 5 个测试类 / 15 个用例：计价与夜间系数、里程时长、AOP 切面、JWT、Roles 越权、WebSocket 处理器 |

启动类上有 `@EnableScheduling` / `@EnableCaching`，WebSocket 由 `WebSocketConfig` 的 `@EnableWebSocket` 开启，
所有框架均为**实际参与运行**，而非只在 pom 中声明。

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
- **工程化**：一键启停脚本、演示数据脚本、接口冒烟测试脚本，本地约 3 分钟可完成部署。

## 目录结构

```
yoyo-ride/
├── backend/                    # Spring Boot 后端（端口 8899）
│   ├── pom.xml                  # Maven 依赖：AOP / POI / Knife4j / Druid / PageHelper / WS / Cache / Validation
│   └── src/
│       ├── main/java/com/netcar/
│       │   ├── annotation/      # @AutoFill 注解、OperationType 枚举
│       │   ├── aspect/           # AutoFillAspect 公共字段自动填充切面
│       │   ├── controller/      # Auth / Public / Order / Driver / Admin / Report / Task
│       │   ├── dto/              # CreateOrderDTO 声明式校验入参
│       │   ├── service/          # 登录认证、计价与订单状态机
│       │   ├── mapper/           # 数据访问层（MyBatis 注解 SQL）
│       │   ├── entity/           # 实体类（对应 10 张数据表）
│       │   ├── common/           # 统一返回、分页、异常、登录上下文、角色校验
│       │   ├── config/           # 双拦截器、CORS、Knife4j、WebSocketConfig
│       │   ├── task/             # OrderTimeoutTask 定时任务
│       │   ├── websocket/       # NotifyWebSocketHandler 实时推送
│       │   └── util/            # JWT、MD5 工具
│       └── test/java/com/netcar/ # 5 个 JUnit 5 测试类
├── frontend/                   # Vue 3 前端（端口 5173）
│   └── src/
│       ├── views/passenger/     # 乘客端页面
│       ├── views/driver/       # 司机端页面
│       ├── views/admin/       # 管理后台页面（含 Excel 报表导出）
│       ├── components/         # 地图组件、ECharts 图表组件
│       ├── layouts/            # 后台整体布局（WebSocket 订阅在此）
│       └── api/                 # Axios 封装
├── sql/                         # 建库建表、演示数据、重建与冒烟测试脚本
├── docs/figs/                   # 架构图、流程图、用例图、类图、E-R 图
├── screenshots/                 # 系统界面截图
├── start-all.bat / 一键启动.bat   # 一键启停
└── 启动说明.txt                 # 部署步骤与常见问题
```

## 快速启动

1. **准备数据库**：本机安装并启动 MySQL，执行 `sql/reset.bat` 一键建库、建表、导入演示数据
   （默认账号 `root / 1234`，可在 `backend/src/main/resources/application.yml` 修改）。
2. **启动后端**：`backend/` 下执行 `mvn spring-boot:run`（或 `mvn package` 后 `java -jar target/netcar.jar`），
   也可运行 `start-backend.bat`，服务端口 `8899`。
3. **启动前端**：`frontend/` 下执行 `npm install && npm run dev`，访问 `http://localhost:5173`。
4. 也可直接运行 `start-all.bat`：自动检测 MySQL、启动后端与前端并打开浏览器。
5. 接口文档 `http://localhost:8899/doc.html`；Druid 监控页 `http://localhost:8899/druid/index.html`
   （`admin / admin123`）；管理端「数据看板」点击"导出 Excel 报表"可下载运营报表。
6. 单元测试：`backend/` 下执行 `mvn test`。

演示账号（三个角色密码均为 `123456`，登录页可一键填充）：

| 角色 | 账号 |
| --- | --- |
| 乘客 | 13800000001 |
| 司机 | 13700000001 |
| 管理员 | admin |

## 测试与缺陷修复

- **单元测试**：`mvn test` 共 15 个用例全部通过，覆盖计价（含夜间系数）、里程与时长估算、
  AOP 切面反射填充、JWT 签发解析、Roles 越权与 WebSocket 会话管理。
- **功能测试**：编写 12 条功能测试用例覆盖三角色主要流程，三角色逐页实测验收 19 个路由。
- **框架能力实测**：17 项检查全通过 —— PageHelper 分页（total/rows/page/size）、Spring Cache 缓存与
  `@CacheEvict` 失效、Bean Validation 空值与坐标越界返回 400、Druid 监控页、WebSocket 握手/定向推送/
  下单广播（含 Vite 代理链路）、Spring Task 超时自动取消且库内状态与取消原因正确，
  并回归越权 403、POI 导出与 47 个接口文档。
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

- 本项目用于课程设计与学习交流，未做生产级部署；密码摘要未加盐、10 张表未建外键约束，
  缓存采用本地实现（未引入 Redis），均可作为后续改进方向。
- `target/`、`node_modules/`、构建产物与课程设计文档未纳入版本管理。
