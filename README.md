# 智慧水文综合服务平台（water-platform）

面向水文、水资源与防汛业务的综合性后端服务平台，为前端「水情一张图（hydrolink-ui）」及第三方系统提供统一的 REST API 与业务能力。系统覆盖水雨情监测、洪水预报、统计服务、预警值班、多通道通知、GIS 与气象、视频物联、内容管理，以及基于 RBAC + ABAC 的权限体系。

- **技术基线**：Spring Boot 2.7.8 · JDK 8（编译目标，运行建议 JDK 17）· MyBatis-Plus 3.5.3.1 · PostgreSQL · Redis
- **服务端口**：`15010`（默认 `dev` 环境）
- **配套前端**：`hydrolink-ui`（Vue 2 + Vite + Leaflet + ECharts，开发端口 `5172`，通过 `/api` 代理访问本服务）
- **接口文档**：Swagger2 / springdoc，路径 `/v3/api-docs`（匿名放行）

---

## 功能说明

### 业务域总览

| 业务域 | 能力说明 |
|--------|----------|
| **水雨情监测** | 雨量、河道水位/流量、水库、蒸发、水质等测站实时与历史数据的采集、存储、查询与 WebSocket 实时推送；站点数据查询统一接入 ABAC 数据范围过滤。 |
| **洪水预报** | 新安江（XAJ）模型、地貌单位线（GIUH）、马斯京根河道演进（Muskingum）、降水产流（PA）、梯级水库/河段级联演进、单站预报与上下游预报；支持 PSO 粒子群参数自动率定、精度评估与预报成果管理。 |
| **统计服务** | 时段累计雨量、日雨量、逐小时累计、TOP 降雨站点；行政区 / 河流 / 流域三维度面雨量（流域按站点权重加权）；河道、水库、水日统计与站点计数。 |
| **预警与值班** | 11 类阈值配置（雨量、水位、涨率、干旱、缺测、超阈、颜色、行政区、闸门水位、电站、电压）；告警检测、告警日志、值班排班、外部转发与通知升级。 |
| **多通道通知** | 短信（SMS4J）、语音外呼（阿里云）、钉钉、企业微信、邮件（Freemarker 模板）、微信模板消息；支持通知规则、渠道账号、人员标签与发送限流。 |
| **GIS 与气象** | GeoTools / GDAL / wContour 空间分析与等值线绘制；NetCDF（NC）气象数据处理与定时任务；地图底图与图层配置、角色图层授权。 |
| **视频与物联** | 海康 / 大华 / 宇视等多厂商视频平台接入与视频组织管理；MQTT 物模型、属性、事件与服务定义。 |
| **内容管理** | 文章、分类、附件管理；微信公众号账号、菜单、消息、二维码、粉丝与用户站点绑定。 |
| **系统与权限** | 用户 / 角色 / 菜单 / 部门 / 子系统 / 字典管理、操作日志；JWT 无状态认证、动态 URL 级功能权限（RBAC）与站点级数据权限（ABAC）。 |

### 核心功能清单

- [x] 多模块 Maven 工程：`common-auth`（认证授权公共模块）+ `water-business`（水利业务主模块）
- [x] 双鉴权模式：`basic`（自建 JWT，默认）/ `oauth2`（Spring Security OAuth2 资源服务器）
- [x] RBAC 动态菜单与 URL 级鉴权：`/sysPortal/init` 一次返回用户信息、菜单树、图层树与子系统
- [x] ABAC 数据权限：策略表达式（如 `region_code:420100`、`basin_code:CHANGJIANG AND type:R`）、优先级合并、SQL 层透明改写、物化作用域与版本化缓存
- [x] 统一响应 `CommonResult{code,message,result}` 与全局异常处理
- [x] 多数据源 + Druid 连接池，兼容 PostgreSQL / MySQL / Oracle / 达梦
- [x] 热点缓存保护（空值缓存、随机 TTL、互斥锁防击穿）与 Ehcache / Redis / Caffeine 多级缓存
- [x] 定时任务体系：Quartz、Spring Scheduler、XXL-JOB，统一总开关 `platform.jobs.enabled`
- [x] 数据初始化脚本：`schema.sql` + `init_data.sql`，可重复执行
- [x] 内部接口保护 `@Inner`、Swagger / springdoc 接口文档

### 认证与权限

- **认证**：`POST /auth/login` 校验 bcrypt 密码后签发 JWT（默认有效期 7 天，请求头 `Authorization: Bearer <token>`），登录令牌 jti 写入 Redis 以支持登出失效。
- **功能权限**：`DynamicSecurityFilter` 按数据库菜单与角色资源做动态 URL 级鉴权；匿名放行 `/auth/login`、`/actuator/**`、`/v3/api-docs`、`/websocket/**` 等路径。
- **数据权限（ABAC）**：`@DataScope` 标注的 Mapper 查询由 `DataScopeInterceptor` 自动注入站点过滤条件；无策略时 fail-closed 返回空集；超管（`data_scope=ALL`）不改写 SQL。策略/站点变更通过版本自增与物化作用域表 `ss_sys_abac_scope` 保持多实例一致。

---

## 系统架构

```
┌──────────────────────────────────────────────────────────────┐
│  客户端层    hydrolink-ui (Vue2) / 第三方系统 / IoT 设备        │
└───────────────────────────┬──────────────────────────────────┘
                            │ HTTP/HTTPS  JSON + JWT Bearer
┌───────────────────────────▼──────────────────────────────────┐
│  接入与安全层                                                   │
│  Spring Security 过滤链：JWT 认证 → 动态 URL 鉴权 → ABAC 上下文  │
└───────────────────────────┬──────────────────────────────────┘
                            │
┌───────────────────────────▼──────────────────────────────────┐
│  应用服务层（water-business + common-auth）                    │
│  Controller → Service → Mapper/DAO → Model/DTO/VO              │
│  缓存切面 / 全局异常 / Quartz + Spring 定时任务                  │
└───────────────────────────┬──────────────────────────────────┘
                            │
┌───────────────────────────▼──────────────────────────────────┐
│  数据持久层  MyBatis-Plus + dynamic-datasource + Druid          │
│  DataScopeInterceptor（SQL 改写，注入 ABAC 过滤）               │
└───────────────────────────┬──────────────────────────────────┘
                            │
┌───────────────────────────▼──────────────────────────────────┐
│  基础设施层  PostgreSQL / Redis / Ehcache+Caffeine / MinIO      │
│  MQTT / 视频 SDK / 微信 SDK / 短信与语音网关                     │
└──────────────────────────────────────────────────────────────┘
```

### 模块划分

```
water-platform（父工程，packaging=pom）
├── common-auth      认证授权公共模块：登录认证（basic/oauth2）、用户/角色/菜单/部门/
│                    系统/字典/数据策略管理、ABAC 策略求值接口、通用响应与工具
└── water-business   水利业务主模块（可执行 jar，主类 WaterBusinessApplication）：
                     预报 forecast、测站数据 sl、统计 stats、通知 notify、视频 video、
                     微信 weixin、值班告警 duty、阈值 threshold、GIS geosuite、
                     内容 cms、物联 iot、ABAC 实现 business 等
```

### 主要业务包（`water-business`）

| 包 | 职责 |
|----|------|
| `forecast` | 洪水预报（最大业务域）：xaj、pso、giuh、muskingum、pa、cascade、calibration、singleforecast、eval、scheduler 等 |
| `sl` | 水文测站数据 `st_*` 表 CRUD、综合水情查询、WebSocket 实时推送 |
| `stats` | 雨量 / 河道 / 水库 / 水日 / 站点计数统计，面雨量计算 |
| `notify` | 通知规则、渠道账号、值班表、多渠道发送与通知升级 |
| `threshold` / `duty` | 11 类阈值配置；遥测站告警检测、告警日志与外部转发 |
| `geosuite` / `meteo` | 等值线绘制、NC 气象数据处理与定时任务 |
| `video` / `iot` | 多厂商视频平台接入；物模型定义与 MQTT 设备接入 |
| `weixin` / `cms` | 公众号管理、消息与粉丝；文章、分类、附件 |
| `ss` | 系统扩展：流域、行政区、AI 知识库、消息、门户配置、地图图层等 |
| `business` | ABAC 数据权限：注解、配置、策略引擎与 SQL 拦截器 |

---

## 技术栈

| 分类 | 组件 |
|------|------|
| 基础框架 | Spring Boot 2.7.8、Spring Security、Spring WebSocket |
| 认证 | JWT（jjwt 0.9.0 / java-jwt 3.11.0）、OAuth2（可选）、Shiro 1.7.0 |
| 持久层 | MyBatis-Plus 3.5.3.1、dynamic-datasource 3.6.0、Druid 1.2.20、PostgreSQL |
| 缓存 | Redis + Redisson 3.16.1、Ehcache、Caffeine |
| 调度 | Quartz、XXL-JOB 2.2.0、Spring Scheduler |
| 空间与气象 | GeoTools 32.3、GDAL、wContour、NetCDF 4.2.20 |
| 消息与集成 | SMS4J 3.3.5、weixin-java-mp 4.4.0、钉钉 SDK、阿里语音、MQTT（paho） |
| 对象存储 | MinIO 7.1.4 |
| 文档与报表 | Springfox Swagger2 2.7.0、springdoc-openapi 1.6.15、EasyExcel 3.3.4、poi-tl 1.10.0、Freemarker |
| 工具库 | Hutool 5.8.26、Fastjson 1.2.79、Lombok、MapStruct |

---

## 快速开始

### 环境要求

- JDK 8 及以上（编译目标 Java 8，建议运行环境 JDK 17）
- Maven 3.6+
- PostgreSQL 15（或兼容版本）、Redis 7
- 可选：MinIO（文件上传）、XXL-JOB Admin（分布式调度）
- 仅联调前端时需要 Node.js >= 18

### 1. 初始化数据库

创建空库后按顺序执行建表与初始化脚本（均为幂等脚本，可重复执行）：

```bash
# 创建数据库（示例）
psql -h 127.0.0.1 -p 5432 -U postgres -c "CREATE DATABASE water_demo;"

# 建表 → 初始化演示数据
psql -h 127.0.0.1 -p 5432 -U water -d water_demo -v ON_ERROR_STOP=1 -f schema.sql
psql -h 127.0.0.1 -p 5432 -U water -d water_demo -v ON_ERROR_STOP=1 -f init_data.sql
```

也可使用模块内聚合入口 `water-business/src/main/resources/database/init_all.sql`（通过 `\ir` 依次引入 7 个子脚本）。详细表结构、脚本说明与可选脚本见 [database/README.md](water-business/src/main/resources/database/README.md)。

### 2. 启动依赖服务

本地可使用 Docker 启动 PostgreSQL 与 Redis（库名 `water_demo`，账号 `water`，密码见 `application-dev.yml` 默认值或通过环境变量覆盖）：

```bash
docker run -d --name water-platform-postgres -p 5432:5432 \
  -e POSTGRES_USER=water -e POSTGRES_PASSWORD=water_demo_local -e POSTGRES_DB=water_demo \
  postgres:15-alpine

docker run -d --name water-platform-redis -p 6379:6379 redis:7-alpine
```

### 3. 构建并启动后端

```bash
# 在仓库根目录构建（含 common-auth 依赖）
mvn -DskipTests clean package

# 启动
java -Dfile.encoding=UTF-8 -Xms512m -Xmx1500m \
  -jar water-business/target/water-business.jar \
  --spring.profiles.active=dev
```

启动完成后服务监听 `http://127.0.0.1:15010`。未携带 Token 访问根路径返回 `401` 属正常现象，说明安全链已生效。

### 4. 启动前端联调（可选）

```bash
cd ../hydrolink-ui
npm install --legacy-peer-deps
npm run dev
```

浏览器打开 `http://localhost:5172/`，前端通过 Vite 代理将 `/api` 转发至 `http://127.0.0.1:15010`。

### 默认演示账号

| 账号 | 密码 | 角色 | 数据范围 |
|------|------|------|----------|
| `admin` | `admin123` | `role_admin` | 全部站点 |
| `operator` | `operator123` | `role_operator` | A 站（行政区划 `420100`） |
| `viewer` | `viewer123` | `role_viewer` | A 站（行政区划 `420100`） |

> 以上为本地演示凭据，**不得用于生产环境**。

---

## 配置说明

环境差异配置位于 `water-business/src/main/resources/application-dev.yml`，支持环境变量覆盖：

| 环境变量 | 默认值 | 说明 |
|----------|--------|------|
| `POSTGRES_HOST` / `POSTGRES_PORT` / `POSTGRES_DB` | `127.0.0.1` / `5432` / `water_demo` | 主库连接 |
| `POSTGRES_USER` / `POSTGRES_PASSWORD` | `water` / `water_demo_local` | 主库账号（演示占位） |
| `JWT_SECRET` | 演示占位 | JWT 签名密钥，**生产必须替换** |
| `MQTT_BROKER` | `tcp://127.0.0.1:1883` | MQTT 设备接入地址 |
| `PLATFORM_DOWNLOAD_PATH` | `./data/download` | 文件下载目录 |

关键配置项（`application.yml`）：

| 配置 | 默认值 | 说明 |
|------|--------|------|
| `server.port` | `15010` | 服务端口 |
| `platform.auth.mode` | `basic` | 鉴权模式：`basic` / `oauth2` |
| `platform.auth.abac.enabled` | `true` | ABAC 数据权限开关 |
| `platform.jobs.enabled` | `false` | 定时任务总开关（关闭后各业务任务均不生效） |
| `platform.hot-cache.enabled` | `true` | 热点缓存保护开关 |
| `platform.video.hik.enabled` | `false` | 海康视频客户端开关 |
| `spring.quartz.auto-startup` | `platform.jobs.quartz.enabled` | Quartz 自动启动 |

> 其他第三方配置（短信、微信、视频、MinIO、XXL-JOB 等）均为本地演示占位值，部署前请参考 [SECURITY.md](SECURITY.md) 替换。

---

## 接口说明

### 统一响应

```json
{ "code": 200, "message": "成功", "result": { } }
```

| code | 含义 |
|------|------|
| 200 | 成功 |
| 400 | 请求参数不正确 |
| 401 | 未登录 / 用户名或密码错误 |
| 403 | 无操作权限 |
| 404 | 请求未找到 |
| 405 | 请求方法不支持 |
| 500 | 系统异常 |

### 主要接口分组

| 根路径 | 业务域 |
|--------|--------|
| `/auth` | 登录 / 登出 |
| `/sysPortal`、`/sysUser`、`/sysRole`、`/sysMenu`、`/sysDataPolicy` | 系统管理与权限（common-auth） |
| `/stats/rainfall`、`/stats/river`、`/stats/rsvr`、`/stats/waterDay`、`/stats/stationCounter` | 统计服务 |
| `/sl/*` | 水文测站数据（雨量、河道、水库、测站基础信息等） |
| `/forecast/**` | 洪水预报（XAJ、PA、Muskingum、梯级、率定等） |
| `/notify/**` | 通知与值班 |
| `/threshold/**` | 阈值配置 |
| `/video/**` | 视频平台 |
| `/weixin/**` | 微信公众号 |
| `/duty/**` | 值班告警 |
| `/iot/**`、`/meteo/**`、`/cms/**`、`/geosuite/**` | 物联 / 气象 / 内容 / GIS |

接口完整清单与参数说明见 [详细设计文档.md](详细设计文档.md) 第 9、10 章。

---

## 定时任务

| 任务 | 说明 | 开关 |
|------|------|------|
| NC 分钟/日小时数据处理 | Quartz 调度，处理 NetCDF 气象数据 | `platform.jobs.nc.enabled` |
| 水文日统计 | Spring Scheduler | `platform.jobs.daily-stats.enabled` |
| 洪水预报 | Spring Scheduler | `platform.jobs.flood-forecast.enabled` |
| 告警检测 | 动态调度 | `platform.jobs.duty-warning.enabled` |
| 通知升级 | Spring Scheduler | `platform.jobs.notify-escalation.enabled` |
| 分布式任务 | XXL-JOB 执行器（`water-demo`，端口 `19010`） | `xxl.job.*` |

总开关 `platform.jobs.enabled` 默认 `false`，生产环境按需开启并评估多实例重复执行问题（建议配合 XXL-JOB 或分布式锁）。

---

## 目录结构

```text
water-platform/
├── common-auth/                 认证授权公共模块
│   └── src/main/java/com/bixww/  auth/basic、auth/oauth、abac、common、xcommon 等
├── water-business/              水利业务主模块（可执行 jar）
│   ├── src/main/java/com/bixww/ forecast、sl、stats、notify、video、weixin、duty、
│   │                             threshold、geosuite、cms、iot、business(ABAC) 等
│   └── src/main/resources/
│       ├── application.yml      通用配置
│       ├── application-dev.yml  开发环境配置（演示占位）
│       ├── database/            数据库初始化脚本与说明
│       ├── persistence/         MyBatis Mapper XML
│       ├── notify-*.yml         通知渠道与模板配置
│       └── video-configs.yml    视频平台配置
├── schema.sql                   全量建表脚本（PostgreSQL）
├── init_data.sql                全量演示数据脚本
├── lib/                         本地依赖 jar（GDAL、wContour、ArcObjects 等）
├── 详细设计文档.md               后端详细设计文档
├── SECURITY.md                  开源安全说明
└── pom.xml                      父工程 POM
```

---

## 文档

- [详细设计文档.md](详细设计文档.md)：系统架构、模块划分、数据库设计、认证授权、ABAC 数据权限、API 设计、核心业务模块、部署运维
- [water-business/src/main/resources/database/README.md](water-business/src/main/resources/database/README.md)：数据库初始化脚本说明与验证记录
- [SECURITY.md](SECURITY.md)：开源使用前的凭据替换与安全注意事项

---

## 安全与许可

- 仓库内所有数据库口令、JWT 密钥、第三方平台密钥均为**演示占位值**，部署前必须通过环境变量或密钥管理替换，详见 [SECURITY.md](SECURITY.md)。
- 演示账号、演示测站与 `SYNTHETIC_DEMO` 历史样本均为虚构数据，不得当作真实测报成果使用。
- 开源许可：仓库暂未包含 LICENSE 文件，使用前请先与维护者确认授权方式。
