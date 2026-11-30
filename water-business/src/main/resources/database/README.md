# 数据库脚本

PostgreSQL 建表与演示初始化脚本统一放在本目录。应用启动不会自动执行这些脚本，部署时需手工执行或接入发布流程。

## 快速开始

先创建空数据库和用户，再执行核心初始化入口：

```bash
export PGPASSWORD='replace-with-local-password'
psql -h 127.0.0.1 -p 5432 -U water -d water_demo \
  -v ON_ERROR_STOP=1 \
  -f water-business/src/main/resources/database/init_all.sql
```

`init_all.sql` 使用 `psql` 的 `\ir` 按相对路径引入子脚本，因此可从仓库根目录或其他目录调用。它只能通过 `psql` 执行，不能直接交给 JDBC 一次性执行。

初始化完成后默认演示账号为：

| 账号 | 密码 | 角色 | 数据范围 |
| --- | --- | --- | --- |
| `admin` | `admin123` | `role_admin` | 全部站点 |
| `operator` | `operator123` | `role_operator` | A 站（行政区划 `420100`） |
| `viewer` | `viewer123` | `role_viewer` | A 站（行政区划 `420100`） |

这些是本地演示凭据，不得用于生产环境。核心脚本重复执行会重新写入演示账号密码、菜单授权和演示业务数据。

## 核心初始化顺序

`init_all.sql` 依次执行以下脚本：

1. `sql/postgres_demo_init.sql`：认证、组织、角色、菜单、RBAC、ABAC、操作日志、测站、水位流量/库容关系及视频演示数据。
2. `sql/hydrolink_portal_init.sql`：门户系统与菜单、底图、图层、角色图层/系统授权、雨量/水情/水库及防洪指标演示数据。
3. `sql/ss_iot_thing_model.sql`：物模型、属性、事件和服务定义。
4. `sql/ss_wechat.sql`：公众号账号、用户、粉丝、栏目、文章、消息、模板、二维码和用户站点关联。
5. `sql/rbac_abac_init.sql`：数据策略表及角色/效果索引；与基础脚本重复建表时使用 `IF NOT EXISTS`。
6. `sql/sys_portal_config.sql`：门户参数表及 hydrolink 雨量阈值、地图参数。
7. `sql/fcst_workflow_init.sql`：单站预报的模拟雨量、运行记录、率定记录和连续逐小时历史样本；新增 6 个模型演示站。

完整结构、逻辑关系和权限模型见 [database-design.md](database-design.md)。

## 可选脚本

| 脚本 | 用途 | 执行条件 |
| --- | --- | --- |
| `procedure.sql` | PostGIS 面雨量反距离加权插值存储过程 | 仅在需要面雨量计算且数据库支持 `ST_CreateFishnet` 时执行；脚本会创建 PostGIS 扩展并运行示例调用 |
| `sql/video_permissions.sql` | 旧视频菜单增量授权 | 默认不执行；包含旧菜单根节点 `video_root` 和旧角色 ID `1`，新环境应使用核心脚本中的 `menu_video` 与 `role_admin` 等演示角色 |
| `sql/LatestReport_job.sql` | 报表相关数据库对象 | 仅在对应报表功能已部署时按需执行 |
| `sql/notify_escalation.sql` | 通知升级相关对象 | 仅在通知模块使用对应表时执行 |
| `sql/notify_rate_limit.sql` | 通知限流相关对象 | 仅在通知模块使用对应表时执行 |
| `sql/drop_basin_rain_station_weight_time_columns.sql` | 删除流域面雨量权重表时间列 | 破坏性变更，执行前必须确认目标库和备份 |
| `db/migration/V1__add_warn_log_unique_constraint.sql` 至 `V7__add_channel_account_keyword.sql` | 预警、通知渠道等历史增量 | 依赖核心 49 表之外的其他业务表；不是本项目当前核心初始化流程的一部分，不能按顺序直接执行 |

`common-auth` 模块中的 `src/main/resources/database/sql/sys_portal_config.sql` 是早期副本；后续维护以本目录 `sql/sys_portal_config.sql` 为准。

## 单站预报与数据来源

`fcst_workflow_init.sql` 新增 6 张表：

| 表 | 用途 |
| --- | --- |
| `ss_fcst_rainfall_scenario` | 模拟雨量情景主表，记录站点、起报时间、时长、种子和来源 |
| `ss_fcst_rainfall_detail` | 模拟雨量逐小时明细，预报只按情景 ID 回读已入库过程 |
| `ss_fcst_forecast_run` | 预报请求、结果、汇总、指标、状态和错误记录 |
| `ss_fcst_history_sample` | 与真实观测分离的历史演示样本 |
| `ss_fcst_params_calibration_config` | 率定配置、独立检验指标、上下游关系和运行状态 |
| `ss_fcst_params_calibration_detail` | 率定参数、上下限和最终取值 |

演示站为 `XAJ_DEMO`、`API_DEMO`、`UP_DEMO`、`DOWN_DEMO`、`MUS_UP_DEMO`、`MUS_DOWN_DEMO`，每个站有 1440 小时连续样本（上下游演示下游站因滞时映射为 1439 条）。历史样本来源统一为 `SYNTHETIC_DEMO`，由对应生产模型按固定参数生成，**不是生产实测数据**。真实业务率定优先读取 `st_pptn_r` 与 `st_river_r`；非演示站在观测不足时拒绝率定，不会静默使用演示样本。

## 验证记录

2026-11-30 的基础库实测：49 张表、462 个字段、10 个测站。当前核心初始化入口包含预报脚本；2026-11-30 对预报脚本单独连续执行两次成功，六个演示站的连续逐小时校验均通过。预报验收报告见仓库 `test-reports/forecast-workflow-smoke-2026-11-30.json`。

此前仅基础脚本的隔离库验证记录：43 表、383 字段、4 测站、3 用户、89 菜单、102 条角色菜单关联；`procedure.sql` 也已单独验证成功。日志位于仓库 `test-reports/db-init-run-1-2026-11-30.log`、`db-init-run-2-2026-11-30.log` 和 `db-procedure-2026-11-30.log`。

## 执行注意事项

- 核心脚本面向 PostgreSQL，不兼容 MySQL 或 SQL Server。
- 执行前备份现有数据库；脚本会覆盖同 ID 的演示数据，并重建部分演示角色菜单授权。
- 多数逻辑关联由应用维护；模拟雨量明细通过物理外键级联删除情景。删除角色、用户、测站、菜单或公众号账号前需先清理关联数据。
- 当前项目没有启用 Flyway/Liquibase 自动迁移。需要版本化迁移时，应在现有数据库基线上单独建立迁移链，不能把演示初始化脚本当作生产迁移。
- `pgcrypto` 用于生成 BCrypt 演示密码；PostGIS 仅由可选面雨量过程使用。
- 水文时序表数据会持续增长，生产环境应按时间分区并制定归档策略。
