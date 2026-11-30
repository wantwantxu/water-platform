# water-platform 数据库设计

## 1. 文档范围

本文对应 `water-business/src/main/resources/database/init_all.sql` 初始化的 PostgreSQL `public` schema 核心数据库，共 **49 张基础表**。结构以 2026-11-30 实际演示库导出结果和当前 SQL 脚本为准。

核心库覆盖认证授权、组织菜单、ABAC 数据策略、地图门户、水文监测、物模型、视频、公众号、单站预报和操作日志。预警通知、报表等历史增量脚本依赖的其他业务表不属于这 49 张核心表。

- 数据库：PostgreSQL 15
- 扩展：`pgcrypto`（演示密码）；PostGIS 仅由可选面雨量存储过程使用
- 字符编码：UTF-8
- 主键：业务表使用字符串业务 ID，时序表使用 `(stcd, tm)` 复合主键，部分配置表使用 `bigserial`
- 外键：业务表主要由应用层维护逻辑关联；`ss_fcst_rainfall_detail.scenario_id` 引用模拟雨量情景并级联删除
- 自动迁移：当前未启用 Flyway/Liquibase，脚本需手工或由发布流程执行

脚本执行方法见 [README.md](README.md)。

## 2. 模块划分

| 模块 | 表 |
| --- | --- |
| 认证与用户 | `ss_sys_user`、`ss_sys_dept`、`ss_sys_users_depts` |
| 角色与菜单 | `ss_sys_role`、`ss_sys_users_roles`、`ss_sys_menu`、`ss_sys_roles_menus`、`ss_sys_system`、`ss_sys_roles_systems` |
| ABAC、字典与日志 | `ss_sys_data_policy`、`ss_sys_dict`、`ss_sys_operation_log` |
| 地图与门户 | `ss_config_map_layer`、`ss_config_map_base_layer`、`ss_sys_roles_layers`、`sys_portal_config` |
| 测站与水文 | `st_stbprp_b`、`st_pptn_r`、`st_river_r`、`st_rsvr_r`、`st_rvfcch_b`、`st_rsvrfcch_b`、`st_rsvrfsr_b`、`st_zqrl_b`、`st_zvarl_b` |
| 视频 | `ss_video_platform`、`ss_video_org` |
| 物模型 | `ss_iot_thing_model`、`ss_iot_thing_property`、`ss_iot_thing_event`、`ss_iot_thing_service_def` |
| 公众号 | `ss_wx_account`、`ss_wx_user`、`ss_wx_fans`、`ss_category`、`ss_article`、`ss_article_files`、`ss_wx_msg`、`ss_wx_msg_reply_rule`、`ss_wx_msg_template`、`ss_wx_template_msg_log`、`ss_wx_qr_code` |
| 单站预报 | `ss_fcst_rainfall_scenario`、`ss_fcst_rainfall_detail`、`ss_fcst_forecast_run`、`ss_fcst_history_sample`、`ss_fcst_params_calibration_config`、`ss_fcst_params_calibration_detail` |
| 微信用户站点 | `ss_users_stations` |

## 3. 逻辑关系

```text
ss_sys_user 1 ── N ss_sys_users_roles N ── 1 ss_sys_role
ss_sys_user 1 ── N ss_sys_users_depts N ── 1 ss_sys_dept
ss_sys_role 1 ── N ss_sys_roles_menus N ── 1 ss_sys_menu
ss_sys_menu N ── 1 ss_sys_menu                 （pid 自关联）
ss_sys_menu N ── 1 ss_sys_system                （sys_id）
ss_sys_role 1 ── N ss_sys_roles_systems N ── 1 ss_sys_system
ss_sys_role 1 ── N ss_sys_data_policy
ss_sys_role 1 ── N ss_sys_roles_layers N ── 1 ss_config_map_layer
ss_sys_system 1 ── N sys_portal_config           （system_code = ss_sys_system.code）

st_stbprp_b 1 ── N st_pptn_r / st_river_r / st_rsvr_r / st_zqrl_b / st_zvarl_b
st_stbprp_b 1 ── 0..1 st_rvfcch_b / st_rsvrfcch_b / st_rsvrfsr_b
ss_video_org N ── 1 ss_video_org                （parent_id 自关联）
ss_video_org N ── 0..1 st_stbprp_b               （stcd）

ss_iot_thing_model 1 ── N ss_iot_thing_property / ss_iot_thing_event / ss_iot_thing_service_def
ss_wx_account 1 ── N ss_wx_msg / ss_wx_msg_template / ss_wx_qr_code / ss_wx_msg_reply_rule
ss_wx_user / ss_wx_fans N ── 1 ss_wx_account     （appid，可空）
ss_category 1 ── N ss_article
ss_article 1 ── N ss_article_files
ss_users_stations N ── 1 ss_sys_user / st_stbprp_b
```

以上箭头表示逻辑关联，不代表数据库存在外键约束。删除父记录时，应用需显式处理子记录；不要依赖数据库级联删除。

## 4. 认证、组织与权限表

### 4.1 用户与组织

| 表 | 主键 | 关键字段与说明 |
| --- | --- | --- |
| `ss_sys_user` | `id` | `username` 唯一且非空；`password` 为 BCrypt；`status`、`lockout`、`failed_login_attempts` 控制登录状态；保存姓名、手机、行政区划和最近登录信息 |
| `ss_sys_dept` | `id` | `pid` 指向父部门，顶层通常为 `0`；`status` 控制启用状态 |
| `ss_sys_users_depts` | `id` | `user_id`、`dept_id`；唯一约束 `(user_id, dept_id)` |

### 4.2 角色、菜单与系统

| 表 | 主键 | 关键字段与说明 |
| --- | --- | --- |
| `ss_sys_role` | `id` | `name`、`description`、`data_scope`；`ALL` 表示全部数据，其他范围由 ABAC 策略和用户站点关系确定 |
| `ss_sys_users_roles` | `id` | `user_id`、`role_id`；唯一约束 `(user_id, role_id)` |
| `ss_sys_system` | `id` | `code` 为系统编码，`hydrolink` 门户使用该编码；`sort`、`status` 控制排序和状态 |
| `ss_sys_menu` | `id` | `pid` 自关联；`path` 为前端路由；`component` 为前端组件；`permission` 为按钮/接口权限标识；`sys_id` 归属系统；`type=1` 通常为目录，`type=4` 为页面或按钮 |
| `ss_sys_roles_menus` | `id` | `role_id`、`menu_id`；唯一约束 `(role_id, menu_id)` |
| `ss_sys_roles_systems` | `id` | `role_id`、`system_id`；唯一约束 `(role_id, system_id)` |

菜单不是通过应用启动自动生成的。前端顶部菜单来自当前账号可访问系统下的角色菜单，隐藏菜单不能作为可见入口，但仍可能参与权限判断。

### 4.3 ABAC 数据策略

`ss_sys_data_policy` 主键为 `id`：

| 字段 | 说明 |
| --- | --- |
| `name` | 策略名称 |
| `description` | 描述 |
| `expression` | 属性表达式，演示数据使用 `region_code:420100` |
| `priority` | 优先级 |
| `effect` | `ALLOW` 或 `DENY` |
| `role_id` | 关联角色，逻辑外键 |
| `create_time` / `update_time` | 创建和更新时间 |

应用处理规则：

1. `ss_sys_user.addvcd` 是用户行政区划属性，`st_stbprp_b.addvcd` 是测站行政区划属性。
2. `OauthUser.dataScope=ALL` 直接视为超级管理员，不受站点范围过滤。
3. 非 `ALL` 角色根据数据策略和用户站点关系计算允许站点集合，再注入 `stcd IN (...)` 条件。
4. `DataScopeInterceptor` 当前只拦截带 `@DataScope` 的 SELECT；写操作通过业务层站点权限校验。
5. Web 请求缺少数据范围上下文时采用 fail closed，避免越权查询。
6. WebSocket 调度线程必须显式设置和清理 `DataScopeContext`，保证异步推送与 HTTP 查询使用相同数据范围。

### 4.4 系统字典

`ss_sys_dict` 保存门户和业务页面使用的字典数据，`dict_type` 为字典分类，`pid` 支持父子字典项，`value` 为文本值，`sort` 控制排序。`/sysDict/listDict` 按 `dict_type` 分组返回，初始化脚本创建表结构，演示字典数据可按部署环境单独维护。

### 4.5 操作日志

`ss_sys_operation_log` 使用 `bigserial` 主键，记录用户、IP、User-Agent、模块、操作、请求 URI/方法、类方法、请求参数、响应、状态、异常和耗时。日志可能包含敏感信息，生产环境应限制查询权限并制定清理周期。

## 5. 地图与门户配置

| 表 | 主键 | 关键字段与说明 |
| --- | --- | --- |
| `ss_config_map_layer` | `id` | `layer_code` 图层编码；`layer_type` 图层类型；`data_source_type` 数据来源；`request_url` 服务地址；`service_type` 服务类型；`style_json`、`config_json` 保存 Leaflet/业务配置；`sys_id` 归属系统；`group_name` 分组 |
| `ss_config_map_base_layer` | `id` | 底图名称、类型、URL、Token、缩放范围、可见性和排序；`config_json` 可保存 Leaflet 参数 |
| `ss_sys_roles_layers` | `id` | 角色可见图层；唯一约束 `(role_id, layer_id)` |
| `sys_portal_config` | `id` | `system_code` + `config_key` 唯一；`config_value` 为文本/JSON 字符串；`config_group`、`sort` 用于门户分组展示 |

hydrolink 预置参数包括：

- `rainWarn_1h=30`
- `rainWarn_3h=50`
- `rainWarn_6h=100`
- `map_center=[31.02, 104.5]`
- `map_zoom=7`
- `map_bounds`
- `map_lock=true`

`config_value` 虽然允许 JSON 字符串，但雨量阈值当前保存为 `'30'` 这样的数字文本，前端读取时需按参数类型转换。底图 URL 是外部服务地址，生产环境应确认可用性、访问政策和坐标系。

## 6. 水文测站与时序数据

### 6.1 测站档案

`st_stbprp_b` 是水文测站主表，`stcd` 为主键：

- `stnm`：测站名称
- `sttp`：测站类型
- `bsnm`：流域名称
- `addvcd`：行政区划，ABAC 使用
- `rvnm`：河流名称
- `lgtd`、`lttd`：经纬度
- `phcd`：测站编码
- `comments`：备注
- `hnnm`、`stlc`：扩展位置信息

### 6.2 时序表

| 表 | 主键 | 主要指标 |
| --- | --- | --- |
| `st_pptn_r` | `(stcd, tm)` | `drp` 时段雨量、`intv` 间隔、`pdr`、`dyp`、`wth` 天气 |
| `st_river_r` | `(stcd, tm)` | `z` 水位、`q` 流量、`xsa`、`xsavv`、`xsmxv`，以及洪水特征和测流质量码 |
| `st_rsvr_r` | `(stcd, tm)` | `rz` 库水位、`inq` 入库流量、`w` 蓄水量、`blrz`、`otq`、`rwptn`、`inqdr` |
| `st_zqrl_b` | `(stcd, lnnm, bgtm, ptno)` | 水位流量关系曲线：`lnnm` 曲线名、`bgtm` 起始时间、`ptno` 点号、`z`、`q` |
| `st_zvarl_b` | `(stcd, mstm, ptno)` | 库容关系：`mstm` 时间、`ptno` 点号、`rz`、`w`、`wsfa` |

时序数据统一使用 `timestamp without time zone`，应用需统一使用同一时区写入和查询。当前演示数据时间按执行初始化时的整点生成。

### 6.3 防洪指标

| 表 | 主键 | 说明 |
| --- | --- | --- |
| `st_rvfcch_b` | `stcd` | 河道站防洪指标：`wrz`、`grz`、`grq` |
| `st_rsvrfcch_b` | `stcd` | 水库站防洪指标：`rsvrtp`、`normz`、`ckflz`、`dsflz`、`fldcp` |
| `st_rsvrfsr_b` | `stcd` | 水库汛限水位：`fsltdz`、`fsltdw` |

### 6.4 面雨量存储过程

可选 `procedure.sql` 创建 `calculate_area_rainfall(start_time, end_time, area_geometry, OUT mean_rainfall)`：

1. 使用 PostGIS `ST_CreateFishnet` 将研究区划分为 10×10 栅格。
2. 计算栅格质心。
3. 使用时间范围内 `st_pptn_r` 与 `st_stbprp_b` 的测站坐标进行反距离加权插值。
4. 对栅格雨量求平均作为面雨量。

限制：`ST_CreateFishnet` 需要较新的 PostGIS；站点距离为 0 时需在业务调用前排除重合点；当前过程未按研究区裁剪栅格，也未限制测站类型。生产使用前应补充这些边界处理和性能测试。

MyBatis 调用声明示例：

```xml
<select id="calculateAreaRainfall" statementType="CALLABLE">
    {call calculate_area_rainfall(
        #{startTime, mode=IN, jdbcType=TIMESTAMP},
        #{endTime, mode=IN, jdbcType=TIMESTAMP},
        ST_GeomFromText(#{areaWkt, mode=IN, jdbcType=VARCHAR}, 4326),
        #{meanRainfall, mode=OUT, jdbcType=DOUBLE}
    )}
</select>
```

Java Mapper 输出参数应使用支持 MyBatis `OUT` 注册的 DTO/Map，不能直接把输出参数声明为 `double` 基本类型。

## 7. 视频表

| 表 | 主键 | 关键字段与说明 |
| --- | --- | --- |
| `ss_video_platform` | `id` | 平台名称、类型、地址、AppKey/AppSecret、启用状态和最近同步时间 |
| `ss_video_org` | `id` | `parent_id` 组织树；`node_type` 区分机构/设备；`platform_type`、`channel_no`、`ip`、`stream_url`、`stcd` 描述设备和测站关系 |

平台密钥属于敏感配置，不应写入演示数据、日志或前端响应。视频菜单和按钮权限由 `ss_sys_roles_menus` 维护；旧的 `video_permissions.sql` 使用旧角色 ID，默认不纳入核心入口。

## 8. 物模型表

| 表 | 主键 | 关键字段与说明 |
| --- | --- | --- |
| `ss_iot_thing_model` | `id` | `model_code` 唯一；模型名称、产品 Key、分类、版本 |
| `ss_iot_thing_property` | `id` | `model_id` 归属模型；`identifier`、`data_type`、`specs`、`access_mode`、`unit`、`value_source`、`calc_method`、`calc_config` |
| `ss_iot_thing_event` | `id` | `model_id`、事件标识、`event_type`、`output_data` JSON |
| `ss_iot_thing_service_def` | `id` | `model_id`、服务标识、同步/异步、输入输出参数 JSON |

物模型使用 JSON 文本保存结构化参数，不额外建立参数子表。当前没有 `(model_id, identifier)` 唯一约束，应用层需避免同一模型下出现重复属性、事件或服务标识。

## 9. 公众号表

| 表 | 主键 | 用途 |
| --- | --- | --- |
| `ss_wx_account` | `appid` | 公众号账号、Secret、Token、AES Key |
| `ss_wx_user` | `openid` | 注册用户及微信资料、手机号、身份证号、订阅信息 |
| `ss_wx_fans` | `openid` | 粉丝资料，与 `ss_wx_user` 并存 |
| `ss_category` | `id` | 文章栏目 |
| `ss_article` | `id` | 文章标题、来源、内容、栏目和发布信息 |
| `ss_article_files` | `id` | 文章附件，`article_id` 关联文章 |
| `ss_wx_msg` | `id` | 微信收发消息 JSON |
| `ss_wx_msg_reply_rule` | `rule_id` | 匹配值、精确匹配、回复内容、生效时段、优先级 |
| `ss_wx_msg_template` | `id` | 模板消息定义和参数 |
| `ss_wx_template_msg_log` | `log_id` | 模板消息发送日志 |
| `ss_wx_qr_code` | `id` | 临时/永久二维码及 Ticket |
| `ss_fcst_rainfall_scenario` | `id` | 模拟雨量情景，`source = SIMULATED` |
| `ss_fcst_rainfall_detail` | `(scenario_id, step)` | 已入库逐小时雨量；`rainfall >= 0` |
| `ss_fcst_forecast_run` | `id` | 预报请求/结果 JSONB、状态、数据源和错误 |
| `ss_fcst_history_sample` | `(stcd, tm)` | 历史演示样本，`source = SYNTHETIC_DEMO`，与真实观测分离 |
| `ss_fcst_params_calibration_config` | `id` | 率定期/检验期、指标、收敛过程、上下游关系 |
| `ss_fcst_params_calibration_detail` | `id` | 率定参数最终值与上下限 |
| `ss_users_stations` | `id` | 微信用户与测站关联，`user_id`、`stcd` 可空 |

`openid` 只在单个公众号内唯一。若未来需要多公众号统一用户，应增加账号维度联合唯一约束和用户主表，不能直接把 `openid` 当作全局用户 ID。文章时间字段当前为字符串，写入格式需保持统一。

## 10. 约束与索引

### 10.1 主键

所有 49 张表均有主键。水文时序表主键顺序为 `(stcd, tm)`，适合按测站和时间范围查询。曲线表主键包含曲线名/时间和点号。

### 10.2 唯一约束

核心脚本包含以下业务唯一约束：

- `ss_sys_user(username)`
- `ss_sys_users_depts(user_id, dept_id)`
- `ss_sys_users_roles(user_id, role_id)`
- `ss_sys_roles_menus(role_id, menu_id)`
- `ss_sys_roles_layers(role_id, layer_id)`
- `ss_sys_roles_systems(role_id, system_id)`
- `ss_iot_thing_model(model_code)`
- `sys_portal_config(system_code, config_key)`
- `ss_fcst_rainfall_detail(scenario_id, step)`
- `ss_fcst_history_sample(stcd, tm)`

### 10.3 普通索引

`rbac_abac_init.sql` 创建：

- `idx_policy_role(role_id)`
- `idx_policy_effect(effect)`

除主键、唯一约束和两个策略索引外，预报脚本另外创建了以下查询索引：

- `idx_fcst_scenario_stcd_time(stcd, create_time DESC)`
- `idx_fcst_run_stcd_time(stcd, create_time DESC)`
- `idx_fcst_run_model_time(stcd, model_key, create_time DESC)`
- `idx_fcst_history_stcd_time(stcd, tm)`

数据量增加后，建议根据真实执行计划补充：

- 时序表 `(stcd, tm DESC)` 或时间分区
- `st_stbprp_b(addvcd)`（ABAC 关联）
- `ss_sys_roles_menus(role_id, menu_id)` 已由唯一约束覆盖
- `ss_sys_menu(sys_id, pid, sort)`
- `ss_config_map_layer(sys_id, visible, sort)`
- `sys_portal_config(system_code, config_group, sort)`
- `ss_wx_msg(appid, openid, create_time)`
- 物模型子表 `(model_id)`

新增索引前应使用 `EXPLAIN (ANALYZE, BUFFERS)` 验证，不要仅凭字段名创建索引。

## 11. 初始化数据

核心入口首次执行的演示数据：

| 数据 | 数量 |
| --- | ---: |
| 用户 | 3 |
| 角色 | 3 |
| 菜单 | 89 |
| 数据策略 | 2 |
| 测站 | 10 |
| 雨量记录 | 4 |
| 河道记录 | 2 |
| 水库记录 | 1 |
| 预报历史演示样本 | 8639 |
| 业务图层 | 2 |
| 底图 | 2 |
| 门户参数 | 7 |

角色权限差异：

- `role_admin`：全部菜单、全部站点，门户图层不额外限制。
- `role_operator`：基础数据、视频设备查询和门户水雨情；ABAC 仅 A 站；可写 A 站业务数据。
- `role_viewer`：基础数据关系曲线和门户雨情；ABAC 仅 A 站；只读。

预报演示站 `XAJ_DEMO`、`API_DEMO`、`UP_DEMO`、`DOWN_DEMO`、`MUS_UP_DEMO`、`MUS_DOWN_DEMO` 属于 `420100`，因此 operator/viewer 也受 A 站相同的 ABAC 范围约束。六个站的历史数据全部标记为 `SYNTHETIC_DEMO`，用于验证模型实现和完整业务链路，不代表生产实测精度。

## 12. 幂等性、备份与运维

### 12.1 幂等边界

当前演示库实测为 49 张表、462 个字段、10 个测站。预报脚本已单独连续执行两次成功，六个演示站均为连续逐小时序列；完整 `init_all.sql` 的 49 表版本尚未重新做双跑验证。

幂等不代表“不清除数据”：

- 同 ID 的演示用户、角色、菜单、测站、视频和门户配置会被覆盖。
- 重复执行会重置三个演示账号的密码。
- 核心脚本会重建其管理的演示角色菜单授权。
- 水文时序演示数据仅在对应表为空时插入。

因此生产环境不能直接执行演示初始化脚本。

### 12.2 常用核对 SQL

```sql
SELECT count(*) AS table_count
FROM information_schema.tables
WHERE table_schema = 'public' AND table_type = 'BASE TABLE';

SELECT id, username, status, lockout
FROM ss_sys_user
ORDER BY id;

SELECT r.name, count(rm.menu_id) AS menu_count
FROM ss_sys_role r
LEFT JOIN ss_sys_roles_menus rm ON rm.role_id = r.id
GROUP BY r.id, r.name
ORDER BY r.id;

SELECT stcd, stnm, addvcd, lgtd, lttd
FROM st_stbprp_b
ORDER BY stcd;
```

### 12.3 备份与恢复

```bash
pg_dump -h 127.0.0.1 -U water -d water_demo -Fc -f water_demo.dump
pg_restore -h 127.0.0.1 -U water -d water_demo_restore --clean --if-exists water_demo.dump
```

恢复前确认目标数据库不存在或可覆盖。时序数据量较大时优先使用物理备份、时间点恢复和按时间分区归档。

### 12.4 数据一致性检查

由于多数表间关系由应用维护，建议在发布前检查：

- 用户角色、角色菜单、角色图层、角色系统关联是否指向存在记录。
- `ss_config_map_layer.id` 是否仍被角色授权引用。
- 水文时序记录的 `stcd` 是否存在于 `st_stbprp_b`。
- 微信用户、消息、模板的 `appid` 是否存在于 `ss_wx_account`。
- 公众号文章的 `category_id` 和附件的 `article_id` 是否有效。

发现孤儿数据时，应先确认是否属于历史归档，再决定补录、清理或调整关联，不要直接批量删除。
