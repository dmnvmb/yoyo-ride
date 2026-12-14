# 部署方案（Nginx + Docker Compose）

课程演示默认走 `start-all.bat` 本机直启；生产形态提供 Nginx 反向代理与容器化编排，
同时把 Redis、阿里云 OSS、微信登录/支付从「本地模拟」切换为真实后端。

## 1. 构建顺序

```bash
# 后端多模块构建（父 pom 在 backend/，产物仍是 backend/target/netcar.jar）
cd backend && mvn -DskipTests package

# 前端静态产物（Nginx 挂载 frontend/dist）
cd frontend && npm install && npm run build
```

## 2. 容器编排

```bash
cd deploy && docker compose up -d --build
```

四个服务：`mysql:8`（挂载 `sql/` 自动建库）、`redis:7`、`backend`（fat jar）、
`nginx:1.25`（静态页 + `/api/` 反向代理 + `/ws/` WebSocket 升级 + `/doc.html`、`/druid/`）。
访问 `http://localhost/`，后端接口在 `http://localhost/api/`。

## 3. 配置切换点

| 能力 | 本机演示（默认） | 生产 / 容器 |
| --- | --- | --- |
| Spring Cache | `spring.cache.type=simple`，ConcurrentMapCacheManager | `--spring.profiles.active=redis` → RedisCacheManager，TTL 10 分钟，不缓存 null 防穿透 |
| 分布式锁 | `netcar.redis.enabled=false`，进程内 ConcurrentHashMap | `true`，Redis SETNX + Lua 解锁 |
| 在线司机状态 | 进程内 Set | Redis Set `netcar:presence:driver`，支持多实例 |
| 文件存储 | `netcar.oss.enabled=false`，写 `upload/` | `true`，阿里云 OSS SDK `putObject` |
| 微信登录 | `netcar.wechat.login.enabled=false`，模拟 openid | `true`，HttpClient 调 `jscode2session` |
| 微信支付 | `netcar.wechat.pay.enabled=false`，模拟预支付号 | `true`，微信支付 APIv3 SDK 签名客户端发起 JSAPI 下单 |

所有降级逻辑都在 `netcar-common` 模块的封装类里，业务代码调用同一接口，
因此切换后端不需要改任何 Controller / Service。

## 4. 可观测接口（管理端鉴权）

| 接口 | 用途 |
| --- | --- |
| `GET /api/admin/framework/overview` | 缓存管理器类型、锁后端、在线状态后端、Redis 连通性、在线司机数 |
| `POST /api/admin/framework/lock-probe` | 分布式锁互斥性与解锁后可重入自检 |
| `GET /api/admin/integration/status` | OSS / 微信登录 / 微信支付当前后端 |
| `POST /api/admin/integration/upload-probe` | 文件上传链路演练 |
| `POST /api/admin/integration/pay-probe` | 预支付链路演练 |

## 5. 说明

`Dockerfile` 里只打后端 fat jar；前端用构建产物静态挂载，符合前后端分离部署。
容器环境通过环境变量覆盖 `spring.datasource.url` 与 `spring.redis.host`，
无需修改 `application.yml`。
