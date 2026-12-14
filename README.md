# 悠悠网约车（YoYo Ride）· 平台的设计与实现

一个面向课程设计的完整网约车平台，包含**乘客端、司机端、管理后台**三套界面和一套 Spring Boot 后端接口，
数据库使用 MySQL。系统可真实跑通「叫车 → 接单 → 行程 → 结算 → 评价」的完整业务闭环。

> 本项目为课程设计独立开发作品，计价、地图、支付均为简化实现，未接入真实地图与支付渠道。

## 项目规模

| 项 | 数据 |
| --- | --- |
| 后端 | Spring Boot 2.7.18 + MyBatis 注解 SQL + Spring AOP，44 个 Java 文件 |
| 前端 | Vue 3 + Vite + Element Plus + ECharts，乘客 / 司机 / 管理员三端 |
| 代码量 | 前后端合计约 7,000 行源码 |
| 数据库 | MySQL 8.0，10 张业务表 |
| 接口 | 6 个 Controller、10 个 Mapper，Knife4j 在线文档收录 43 个接口 |

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 前端 | Vue 3 + Vite + Element Plus + ECharts + Axios |
| 后端 | Spring Boot 2.7.18 + MyBatis + Spring AOP + JWT + Knife4j + Apache POI + Maven |
| 数据库 | MySQL 8.0（utf8） |
| 运行环境 | JDK 21、Node.js 22 |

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
- **报表与接口文档**：ECharts 数据看板 + Apache POI 导出三工作表 Excel（运营概览、近 14 日趋势、司机排行）；
  Knife4j 提供 `/doc.html` 在线接口文档。
- **统一异常与业务约束**：`GlobalExceptionHandler` 把业务异常转为友好提示，其它异常统一返回通用信息，不向前端回显 SQL；
  评分范围 1–5、充值上限与充值事务均做了边界校验。
- **工程化**：一键启停脚本、演示数据脚本、接口冒烟测试脚本，本地约 3 分钟可完成部署。

## 目录结构

```
yoyo-ride/
├── backend/                    # Spring Boot 后端（端口 8899）
│   ├── pom.xml                  # Maven 依赖：AOP / POI / Knife4j
│   └── src/main/java/com/netcar/
│       ├── annotation/          # @AutoFill 注解、OperationType 枚举
│       ├── aspect/              # AutoFillAspect 公共字段自动填充切面
│       ├── controller/          # Auth / Public / Order / Driver / Admin / Report
│       ├── service/             # 登录认证、计价与订单状态机
│       ├── mapper/              # 数据访问层（MyBatis 注解 SQL）
│       ├── entity/              # 实体类（对应 10 张数据表）
│       ├── common/              # 统一返回、分页、异常、登录上下文、角色校验
│       ├── config/              # 双拦截器、CORS、Knife4j 配置
│       └── util/                # JWT、MD5 工具
├── frontend/                   # Vue 3 前端（端口 5173）
│   └── src/
│       ├── views/passenger/     # 乘客端页面
│       ├── views/driver/        # 司机端页面
│       ├── views/admin/         # 管理后台页面（含 Excel 报表导出）
│       ├── components/          # 地图组件、ECharts 图表组件
│       ├── layouts/             # 后台整体布局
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
5. 接口文档 `http://localhost:8899/doc.html`；管理端「数据看板」点击"导出 Excel 报表"可下载运营报表。

演示账号（三个角色密码均为 `123456`，登录页可一键填充）：

| 角色 | 账号 |
| --- | --- |
| 乘客 | 13800000001 |
| 司机 | 13700000001 |
| 管理员 | admin |

## 测试与缺陷修复

编写 12 条功能测试用例覆盖三角色主要流程，并以三角色逐页实测验收 19 个路由。
过程中定位并修复 9 项缺陷，包括司机列表 `GROUP BY` 与 `ONLY_FULL_GROUP_BY` 冲突、横向越权、
行程中可取消、司机收益与营业额统计口径不一致、订单号重复、评分越界、充值非事务、异常回显 SQL 等。

新增能力同样经过实测：三角色登录与 43 个接口文档、乘客/司机越权访问管理端返回 403、
POI 导出为 3 个工作表的合法 xlsx、下单后 `createTime` 由 AOP 切面填充并写入数据库，均验证通过。

## 界面截图

| 登录 | 乘客叫车 | 司机大厅 |
| --- | --- | --- |
| ![登录](screenshots/0-login.png) | ![乘客叫车](screenshots/p1-ride.png) | ![司机大厅](screenshots/d1-hall.png) |

| 管理后台 | 司机收益 | 乘客钱包 |
| --- | --- | --- |
| ![管理后台](screenshots/a1-dashboard.png) | ![司机收益](screenshots/d3-income.png) | ![乘客钱包](screenshots/p3-wallet.png) |

## 说明

- 本项目用于课程设计与学习交流，未做生产级部署；密码摘要、外键约束、单元测试等方面仍有可改进空间。
- `target/`、`node_modules/`、构建产物与课程设计文档未纳入版本管理。
