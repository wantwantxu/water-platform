# hydrolink-ui 后端对接与测试汇总

- 日期：2026-11-30
- 后端：`D:/Work/Code/my/water-platform`
- 前端：`D:/Work/Code/github/hydrolink-ui`
- 认证模式：auth-basic 单应用认证
- 权限模型：RBAC + ABAC
- 数据库：PostgreSQL `water_demo`
- 缓存：Redis

## 1. 对接范围

已完成或验证：

1. 顶部动态菜单：由 `/sysPortal/init?systemCode=hydrolink` 返回，按角色过滤。
2. 图层控制：角色图层关联、图层树和门户初始化数据已对接。
3. 底图：底图配置由门户接口返回，前端保留原有底图切换行为。
4. 水雨情：实时雨情、历史雨情、累计雨量、雨量排行、超警雨量、实时水情、河道、水库、河道预警和水库汛限接口已联调。
5. RBAC：菜单、图层、系统和接口写权限按角色生效。
6. ABAC：HTTP 与 WebSocket 均按角色允许站点集合过滤数据。
7. WebSocket：`/websocket/1` 已实现 Token 认证、心跳、三类水雨情推送、ABAC 数据范围和连接清理。
8. 初始化 SQL：角色系统、角色图层和演示水雨情数据支持重复执行。

未为没有对应后端接口的纯前端功能新增 Controller、API 或数据库表；此类功能按约定标记为：`无对应后端接口，已按要求跳过。`

## 2. 本次修复的真实缺陷

1. WebSocket 后端接口缺失：新增 Handler、配置、JWT/Redis 会话校验、心跳和数据推送。
2. Vite 缺少 WebSocket 开发代理：新增 `/websocket` 的 `ws: true` 代理。
3. 浏览器 WebSocket 无法传 Token：连接地址增加 `token` 查询参数。
4. WebSocket 调度器单线程易被慢客户端阻塞：改为双线程调度并开启取消任务移除。
5. WebSocket 传输异常和关闭流程未统一取消任务：统一关闭并取消周期任务。
6. WebSocket 管理员 `dataScope=ALL` 未识别：与 HTTP 权限保持一致。
7. WebSocket 认证失败关闭码不正确：由 1003 修正为策略拒绝关闭码 1008。
8. viewer 可写雨量和河道：写接口增加 `role_admin`、`role_operator` 角色限制。
9. operator 可跨站写入：增加站点数据权限校验，禁止写非授权站点。
10. operator 可在无站点条件时执行宽范围删除：无明确站点范围时拒绝删除。
11. 写权限注解误用不存在的 `ROLE_1`、`ROLE_2`：改为真实角色 ID `role_admin`、`role_operator`。
12. 雨量 DTO 缺少 SQL 已使用的 `pdr`、`wth`：补齐字段和 getter/setter，修复新增、修改、批量新增 500。
13. 雨量查询 ABAC 表别名不匹配：修正 Mapper `@DataScope` 表别名。
14. 实时水情站名查询引用错误字段：改为 `s.stnm`。
15. 水库站名查询缺少站点表关联：改为 `EXISTS` 关联 `st_stbprp_b`。
16. 空列表缓存返回 null：统一归一化为空数组。
17. 前端站列表参数 typo：`querParam` 修正为 `queryParam`。
18. 预警接口失败时误显示 0：改为 `--`，不伪装成功数据。
19. 累计雨量和过程线缺少空数据防御：空值显示 `--`。
20. Mock 默认开启：改为默认关闭，仅 `VITE_USE_MOCK=true` 时启用。
21. 隐藏父菜单丢弃可见子菜单：隐藏当前节点后继续递归子菜单。
22. 字典加载失败导致退出登录：降级为空字典并保留登录状态。
23. 登录成功后路由守卫重复初始化：复用已完成初始化 Promise。
24. 组件销毁后待执行重连仍创建连接：清理定时器、回调和 socket 引用。
25. 初始化 SQL 跨小时重复执行会累积演示数据：改为空表才插入，关联记录使用冲突忽略。
26. HTTP/WebSocket 测试脚本缺少真实断言和失败退出码：补充权限、ABAC、认证、清理与心跳断言。

## 3. 真实测试结果

### 3.1 构建与单元测试

| 项目 | 结果 |
|---|---|
| 前端生产构建 | 通过，Vite 5.4.21，1932 modules，退出码 0 |
| 后端 Maven 打包 | 通过，`BUILD SUCCESS` |
| StationAccessGuard 单测 | 4/4 通过 |
| ABAC 历史测试 | 14/14 通过 |
| 初始化 SQL 连续执行两次 | 数据量一致：雨量 4、河道 2、水库 1 |
| 测试数据清理 | 剩余数量 0 |

前端构建仍有非阻塞警告：Sass legacy JS API、CSS 压缩和单个 chunk 超过 500 kB；不影响本次构建退出码。

### 3.2 HTTP API 矩阵

执行脚本：

```bash
node test-reports/hydrolink_integration_check.mjs
```

报告：

```text
test-reports/hydrolink-api-matrix-2026-11-30-r3.json
```

结果：

- admin、operator、viewer 三个账号各 20 个读取用例，共 60 个读取用例。
- 全部 HTTP 200、业务码 200。
- 动态菜单：
  - admin：`/index`、`/rainfall`、`/water`
  - operator：`/index`、`/rainfall`、`/water`
  - viewer：`/index`、`/rainfall`
- 数据范围：
  - admin：A/B/C/D
  - operator：仅 A
  - viewer：仅 A
- 缓存隔离：
  - admin 重复读取一致：A/C
  - operator 只能读取 A
- 写权限：
  - operator 新增、修改、批量新增 A 站雨量：成功
  - operator 新增 A 站河道：成功
  - operator 写 B 站雨量、修改 B 站雨量、写 B 站河道：403
  - operator 无站点条件删除：403
  - viewer 新增、批量新增、删除、修改雨量及新增河道：全部 403
- 测试数据最终清理为 0。

### 3.3 WebSocket 直连

执行脚本：

```bash
node test-reports/hydrolink_websocket_check.mjs
```

报告：

```text
test-reports/hydrolink-websocket-2026-11-30.json
```

结果：

- 三个账号均收到 `ping` 心跳响应。
- 三个账号均收到 `rbjointrain`、`water`、`reservoir` 三类消息。
- admin 返回授权范围数据：
  - 雨量：A、C
  - 水情：A、B、D
  - 水库：D
- operator/viewer：
  - 雨量：仅 A
  - 水情：仅 A
  - 水库：空列表，符合其站点范围
- 无 Token：关闭码 1008。
- 非法 Token：关闭码 1008。
- 断言失败数：0。

### 3.4 WebSocket 经 Vite 代理

执行命令：

```bash
HYDROLINK_WS_BASE=ws://127.0.0.1:5172 \
HYDROLINK_WS_REPORT=./hydrolink-websocket-vite-proxy-2026-11-30.json \
node test-reports/hydrolink_websocket_check.mjs
```

报告：

```text
test-reports/hydrolink-websocket-vite-proxy-2026-11-30.json
```

结果与直连一致，失败数 0。

## 4. 运行地址与演示账号

- 前端：<http://127.0.0.1:5172/>
- 后端：<http://127.0.0.1:15010>

| 账号 | 密码 | 角色 | 数据范围 |
|---|---|---|---|
| admin | admin123 | role_admin | ALL |
| operator | operator123 | role_operator | A |
| viewer | viewer123 | role_viewer | A |

## 5. 待运行验证

以下项目因 Qoder 内置 Browser 当前未提供可见面板，指针操作被宿主以 `NATIVE_BROWSER_VIEWPORT_UNAVAILABLE` 阻止，未通过脚本点击绕过，因此保留为“待运行验证”：

1. 浏览器实际登录后的页面跳转。
2. 顶部动态菜单的实际点击与路由切换。
3. 图层控制面板的实际勾选与地图图层变化。
4. 底图实际切换。
5. 雨情、水情页面的实际点击、网络请求和控制台检查。
6. operator/viewer 在浏览器中的菜单与按钮级差异验收。

需打开本会话的 Browser 面板后补做。不得将上述项目表述为已经通过浏览器验收。

## 6. 代码审查

- 已按用户选择使用 OpenCodeReview delegate 模式。
- 上一轮 delegate 审查覆盖前端 19 个文件、后端 21 个集成相关文件，均无跳过。
- 全仓 OCR 历史审查报告保存在：
  - `test-reports/ocr-delegate-findings-2026-11-30.json`
  - `test-reports/ocr-delegate-verification-2026-11-30.json`
  - `test-reports/ocr-delegate-coverage-2026-11-30.json`
- 本次最终前端预览：`test-reports/ocr-hydrolink-final-preview.json`，20 个可审查文件。
- 本次后端全仓预览包含大量历史未提交文件，未将 853 个文件伪装成本次 hydrolink 集成审查范围；最终 WebSocket 关闭码、DTO 和权限修正已做宿主复核并通过真实回归。

## 7. 交付状态

- 当前改动尚未提交、尚未推送。
- 用户此前授权推送的仅为 hydrolink-ui 对接前基线提交和标签，未扩展解释为授权推送本次集成改动。
