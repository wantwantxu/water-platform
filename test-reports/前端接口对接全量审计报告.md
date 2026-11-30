# 前端接口对接全量审计报告

- 审计日期：2026-11-27
- 逐界面操作回归日期：2026-11-30
- 后端仓库：`D:\Work\Code\my\water-platform`
- 前端仓库：`D:\Work\Code\github\datahub-ui`
- 前端地址：`http://127.0.0.1:5173`
- 后端地址：`http://127.0.0.1:15010`
- 审计原则：只把实际执行并有证据的结果标记为通过；HTTP 200 不等于业务成功；未执行项不标记为通过；前端已调用但后端不存在的接口记为“接口缺失”，不按“无对应接口”跳过。

## 1. 结论摘要（2026-11-27 页面加载阶段）

本轮以真实浏览器页面加载、页面局部网络记录、认证后 HTTP 调用和前端静态调用核对为主要证据，完成了当前动态菜单下 **65 个可见页面** 的接入审计。

| 指标 | 数量/结果 | 口径说明 |
|---|---:|---|
| 后端 HTTP 映射 | 725 | 已按最新源码重新生成接口清单；本轮没有逐接口执行 725 次请求 |
| 后端定时任务 | 7 | 不属于前端页面接口范围，未执行 |
| 当前可见前端页面 | 65 | 首页 1 个 + 动态菜单叶子页面 64 个 |
| 页面局部 API 请求 | 203 | 使用 `includePreservedRequests: false`，避免历史请求污染 |
| 纳入核对的唯一业务端点 | 61 | 页面加载实际观察 58 个 + 值班操作静态发现 3 个 |
| 页面加载唯一业务端点 | 58 | 已排除每页公共请求 `sysUser/getList`、`sysUser/listResource` |
| HTTP 200 / 请求层可达 | 42 | 只代表路由和请求到达后端，不代表业务数据全部正确 |
| HTTP 404 / 后端端点缺失 | 16 | 页面加载阶段实际观察 |
| 静态补充发现的缺失端点 | 3 | `ssdutyuser/copyDay`、`clearDay`、`swap` |
| 页面加载及值班静态核对确认缺失 | 19 | 16 个实际 404 + 3 个操作接口静态缺失；不是全部按钮级接口的最终总数 |
| 已修复问题 | 23 类 | 详见第 4 节；涉及 19 个导入页、13 个上传页、实时水情保存及多个 API/路由文件 |
| 无业务接口调用、按要求跳过 | 5 个页面 | 页面仅加载公共用户/菜单请求，未发现对应后端业务调用 |
| 页面渲染错误 | 6 | 全部为 `/video/*` 页面调用不存在的 `/vision/*` 端点 |
| 待运行验证 | 2 类 | 其余业务表初始化后的业务验证、全按钮级点击审计；实时水情保存已单独回归通过 |

**最终判断：**

1. 前端与已有后端的主要路由、方法、参数、请求体和动态菜单问题已修复，并通过真实浏览器页面加载复测。
2. 页面加载及值班静态核对范围内仍有 **19 个前端已调用但后端不存在的端点**，其中知识库 7 个唯一端点、视频智能分析 3 个、物联网召测 2 个、注册用户/分组 2 个、值班管理 5 个。该数量不代表所有按钮级操作接口已完成盘点。
3. 当前演示数据库仍未完整初始化，多个页面请求虽然路由可达，但会因缺少业务表返回业务码 500，不能标记为业务通过。实时水情保存所缺的 `st_river_r` 表已补齐并完成真实保存回归，其余缺失表继续如实保留。
4. 本轮已使用本机 JDK 17 和 Maven 完成后端 `package -DskipTests`，构建成功；完整 `mvn test` 未在本轮执行，历史 JUnit 结果不作为本轮重跑证据。
5. 本轮完成了 65 个页面导航及页面加载 API 审计，但没有逐页点击所有查询、保存、修改、删除按钮，不能声称“所有按钮均已实测”。

## 2. 审计范围与证据

### 2.1 主要证据文件

- [浏览器 65 路由审计 JSON](browser-route-audit.json)：逐页面路径、页面名称、渲染错误、页面局部 API 方法/路径/HTTP 状态、控制台错误。
- [既有后端接口清单](endpoint-inventory.json)：最新源码扫描得到 725 个 HTTP 映射及 7 个定时任务。
- [机器可读审计汇总](audit-summary.json)：历史 Maven/JUnit、DataX、依赖和未修复事项记录。
- [全量接口逐项明细](endpoint-details.md)：既有后端接口源码位置和实测状态。
- [前端生产构建](#81-前端构建)：本轮最后修改后执行 `npm run build` 成功。

### 2.2 浏览器审计方法

1. 使用已认证的管理员会话进入前端。
2. 逐页导航到动态菜单产生的 65 个可见路由。
3. 每个页面读取当前页面局部网络历史，不使用跨页面保留请求。
4. 记录页面是否进入应用错误边界，以及业务 API 的 HTTP 状态。
5. 对修复后的上传页面、动态菜单、子菜单展开和关键接口进行补充复测。

浏览器证据生成时间：`2026-11-27T09:20:28.739Z`。

### 2.3 页面模块分布

| 模块 | 页面数 |
|---|---:|
| 系统设置 `/sys` | 15 |
| 基础数据 `/datamng` | 12 |
| 人工智能 `/ai` | 8 |
| 物联网 `/iot` | 7 |
| 视频监控 `/video` | 7 |
| 监测数据 `/sl323` | 6 |
| 公众号管理 `/wechat-manage` | 6 |
| 水旱灾害 `/floods` | 3 |
| 首页 `/index` | 1 |
| **合计** | **65** |

知识库相关页面当前为 **8 个可见叶子页面**，不是旧资料中的 9 个。前端虽然按约定不补知识库后端，但这些页面实际发起了 `/kbapi/*` 请求，依据审计规则仍记录为“接口缺失”，没有静默跳过。

## 3. 运行时权限与认证验证

### 3.1 单应用认证

- 登录接口：`POST /auth/login`
- 请求体：JSON `{ "username": "...", "password": "..." }`
- 令牌返回字段：`result.token`、`result.accessToken`
- 请求方式：Bearer JWT
- 单会话：Redis 保存 token `jti`，新登录会使旧 token 失效

### 3.2 RBAC / ABAC 实测

使用管理员、操作员、只读用户调用：

```http
GET /sl/stStbprpB/list?current=1&size=10&stnm=A
```

| 账号 | 返回行数 | 结论 |
|---|---:|---|
| 管理员 | 2 | 可访问 A/B 站点 |
| 操作员 | 1 | 仅返回 A 站点 |
| 只读用户 | 1 | 仅返回 A 站点 |

该结果证明动态菜单/RBAC 与站点数据范围 ABAC 已实际生效。部分系统接口仍缺少方法级 RBAC 注解，菜单隐藏不等于直接 HTTP 调用也被拒绝，此项继续保留为安全待办，不在本轮接口对接修复中擅自改变权限模型。

## 4. 已修复问题

本轮共修复 **23 类明确接口对接问题**。以下“已验证”均指有实际浏览器或 HTTP 证据，不以静态推断代替。

| # | 问题 | 修复内容 | 验证结果 |
|---:|---|---|---|
| 1 | Axios 覆盖显式 JSON 请求体 | 非 GET 请求不再用 `config.params` 覆盖已有 `config.data` | 曲线保存 JSON 请求体实际到达 Controller |
| 2 | 前后端分页参数不一致 | DynamicTable 同时发送 `pageNo/pageSize` 与 `current/size` | 分页列表页面加载正常 |
| 3 | 实时水情站点参数不匹配 | `stcd` 同步映射为 `stcdList` | `/sl/stRiverR/listHistoricalData` 返回 HTTP 200 |
| 4 | 测站基本信息查询参数不匹配 | `stnm` 同步映射为 `stnmLike` | 管理员/操作员/只读用户实测通过 |
| 5 | 实时雨情路由与请求方法错误 | 列表改为 `GET /sl/stPptnR/list`；保存/修改/删除对齐后端 | 路由不再 404，进入业务层 |
| 6 | 河道站防洪指标路由错误 | 对齐 `/sl/stRvfcchB/*`，删除/修改补充 `stcd` | 路由不再 404，进入业务层 |
| 7 | 库站防洪指标前缀错误 | 对齐 `/sl/stRsvrfcchB/*` | 路由不再 404，进入业务层 |
| 8 | 库站汛限水位前缀错误 | 对齐 `/sl/stRsvrfsrB/*` | 路由不再 404，进入业务层 |
| 9 | 导出地址错误 | 修正河道防洪指标、库站防洪指标、汛限水位导出 URL | 静态路径与后端映射一致 |
| 10 | 曲线保存旧键参数丢失 | 保留 JSON body，同时传递 `oldLnnm/oldBgtm/oldPtno/oldMstm` | 临时记录新增后删除，数据库复核无残留 |
| 11 | 蒸发量统计操作映射颠倒 | 编辑调用 update，删除调用 delete | 代码复核通过，页面加载无渲染错误 |
| 12 | 物联网召测、流量计算站点下拉不可用 | 改用 `/sl/stStbprpB/list` 并正确解包返回结构 | 两个页面站点列表请求 HTTP 200 |
| 13 | 物模型返回结构兼容不足 | 同时兼容数组与 `{ records }` | `/ss/iotThingModel/list` 请求 HTTP 200 |
| 14 | 微信栏目接口路径错误 | 修正为 `/wxadmin/category/listAll` | 栏目管理、文章发布请求 HTTP 200 |
| 15 | 微信文章删除参数未拼入 URL | 删除请求启用 `joinParamsToUrl` | 与后端 `@RequestParam` 契约一致 |
| 16 | 19 个导入页成功码判断错误 | 将业务成功码 `0` 改为后端实际使用的 `200` | 所有导入页静态复核通过 |
| 17 | 动态菜单 getter 与 state 重名 | getter 更名并更新所有消费者 | 动态菜单不再回退到旧静态路由 |
| 18 | 顶栏菜单按名称匹配失败 | 改为按 `/datamng`、`/iot`、`/wechat-manage`、`/ai` 路径匹配 | 顶栏与动态路由一致 |
| 19 | 顶栏图标映射遗漏 | 补齐四个顶级菜单图标 | 页面显示正常 |
| 20 | 隐藏权限子节点导致叶子页面不可达 | 仅用可见子节点判断父路由；有 `viewPath` 时按叶子处理 | 视频设备等页面可访问 |
| 21 | 动态子菜单点击不展开 | `nextTick` 后更新菜单渲染 key | 浏览器实际点击“监测数据”展开成功 |
| 22 | 13 个上传页未从 `setup()` 返回 `getUploadHeaders` | 全部补充返回；6 个可见受影响页面重新审计 | 6 个页面均无错误边界，控制台无该异常 |
| 23 | 实时水情新增/修改路由、请求体、时间格式和字段缺失 | 对齐既有 `/sl/stRiverR/batch`，JSON body 改为数组；DTO 增加前端字段并接受页面时间格式；初始化 SQL 补充 `st_river_r` | 真实 POST 返回业务码 200、影响 1 行；数据库 12 个字段逐一核对一致；测试记录已清理 |

### 4.1 关键修复文件

- Axios 请求体：[axios/index.ts](../../../github/datahub-ui/src/utils/http/axios/index.ts)
- 动态分页：[dynamic-table.vue](../../../github/datahub-ui/src/components/dynamic-table/dynamic-table.vue)
- 动态菜单 getter：[getters.ts](../../../github/datahub-ui/src/store/modules/async-route/getters.ts)
- 路由守卫：[router-guards.ts](../../../github/datahub-ui/src/router/router-guards.ts)
- 动态路由生成：[generator-routers.ts](../../../github/datahub-ui/src/router/generator-routers.ts)
- 顶栏布局：[layout/index.vue](../../../github/datahub-ui/src/layout/index.vue)
- 子菜单展开：[menu.vue](../../../github/datahub-ui/src/layout/menu/menu.vue)
- 上传头工具：[upload.ts](../../../github/datahub-ui/src/utils/http/upload.ts)

## 5. 页面运行时审计结果

### 5.1 总体结果

- 65 个页面全部完成导航。
- 59 个页面未进入应用错误边界。
- 6 个页面进入错误边界，全部由缺失的 `/vision/*` 接口引起。
- 42 个唯一业务端点返回 HTTP 200。
- 16 个唯一业务端点返回 HTTP 404。
- HTTP 200 的端点中仍有业务码 500，主要原因是演示库业务表未完整初始化，不能把 42 个端点全部记为“业务通过”。

### 5.2 页面渲染错误清单

| 页面 | 路径 | 触发请求 | 结果 |
|---|---|---|---|
| 智能分析配置 | `/video/ai-config` | `GET /vision/capabilities` | HTTP 404，页面错误边界 |
| 视觉数据集 | `/video/dataset` | `GET /vision/datasets` | HTTP 404，页面错误边界 |
| 图像标注 | `/video/annotate` | `GET /vision/datasets` | HTTP 404，页面错误边界 |
| 模型训练 | `/video/train` | `GET /vision/datasets` | HTTP 404，页面错误边界 |
| 模型仓库 | `/video/models` | `GET /vision/models` | HTTP 404，页面错误边界 |
| 在线识别 | `/video/recognize` | `GET /vision/models` | HTTP 404，页面错误边界 |

### 5.3 已确认业务码 500 的路由修复接口

以下接口已经不再表现为路由缺失，真实请求可以到达 Controller/业务层，但演示库缺少对应业务表或数据，返回 HTTP 200、业务码 500。因此状态记为“路由修复完成，业务验证待数据库初始化”，不记为通过。

| 接口 | 当前状态 |
|---|---|
| `GET /sl/stRvfcchB/list` | HTTP 200 / 业务码 500 |
| `GET /sl/stRsvrfcchB/list` | HTTP 200 / 业务码 500 |
| `GET /sl/stRsvrfsrB/list` | HTTP 200 / 业务码 500 |
| `GET /wxadmin/category/listAll` | HTTP 200 / 业务码 500 |
| `GET /ss/iotThingModel/list` | HTTP 200 / 业务码 500 |
| `GET /sl/stPptnR/list` | HTTP 200 / 业务码 500 |
| `POST /sl/stPptnR` | HTTP 200 / 业务码 500 |
| `DELETE /sl/stPptnR` | HTTP 200 / 业务码 500 |
| `POST /sl/stRvfcchB/save` | HTTP 200 / 业务码 500 |
| `POST /sl/stRvfcchB/update/{id}` | HTTP 200 / 业务码 500 |
| `DELETE /sl/stRvfcchB/delete/{id}` | HTTP 200 / 业务码 500 |

## 6. 前端已调用但后端不存在的接口

按照审计规则，以下端点不能标记为“无对应后端接口，已按要求跳过”，因为前端已经实际发起调用或已在操作函数中调用。

### 6.1 页面加载阶段实际返回 404 的 16 个端点

| # | 方法 | 前端调用路径 | 涉及页面 | 处理结论 |
|---:|---|---|---|---|
| 1 | GET | `/ssdutyuser/staff` | 值班管理 | 后端缺失，不新增 |
| 2 | GET | `/ssdutyuser/swapLogs` | 值班管理 | 后端缺失，不新增 |
| 3 | GET | `/kbapi/kb/databases` | 企业知识、RAG检索、知识图谱、Agent规划、生成结果 | 知识库范围，按约定不补；记录为缺失 |
| 4 | GET | `/wxadmin/user/list` | 注册用户管理 | 后端缺失，不新增 |
| 5 | GET | `/wxadmin/userTags/list` | 用户分组管理 | 后端缺失，不新增 |
| 6 | GET | `/vision/capabilities` | 智能分析配置 | 后端缺失，不新增 |
| 7 | GET | `/ingestion/command/stats` | 召测管理 | 后端缺失，不新增 |
| 8 | GET | `/ingestion/command/logs` | 召测管理 | 后端缺失，不新增 |
| 9 | GET | `/vision/datasets` | 视觉数据集、图像标注、模型训练 | 后端缺失，不新增 |
| 10 | GET | `/kbapi/kb/agent/config` | Agent规划 | 知识库范围，按约定不补；记录为缺失 |
| 11 | GET | `/kbapi/kb/tools` | Agent规划、调用工具 | 知识库范围，按约定不补；记录为缺失 |
| 12 | GET | `/vision/models` | 模型仓库、在线识别 | 后端缺失，不新增 |
| 13 | GET | `/kbapi/kb/threads` | 生成结果 | 知识库范围，按约定不补；记录为缺失 |
| 14 | GET | `/kbapi/kb/ops/expiry` | 知识运营 | 知识库范围，按约定不补；记录为缺失 |
| 15 | GET | `/kbapi/kb/ops/audit` | 知识运营 | 知识库范围，按约定不补；记录为缺失 |
| 16 | GET | `/kbapi/kb/eval/sets` | 质量评测 | 知识库范围，按约定不补；记录为缺失 |

### 6.2 静态核对补充发现的 3 个操作端点

| # | 方法 | 前端调用路径 | 说明 |
|---:|---|---|---|
| 17 | POST | `/ssdutyuser/copyDay` | 值班复制操作调用，后端无对应映射 |
| 18 | POST | `/ssdutyuser/clearDay` | 值班清空操作调用，后端无对应映射 |
| 19 | POST | `/ssdutyuser/swap` | 值班换班操作调用，后端无对应映射 |

### 6.3 知识库范围说明

知识库按此前约定不进行后端对接，但当前前端仍有 8 个可见知识库页面，并实际调用了 7 个唯一 `/kbapi/*` 端点。为了不虚报接口正常，本报告将其记录为“接口缺失，按范围约定不修复”，而不是“无对应接口，已跳过”。

## 7. 无对应后端接口、已按要求跳过的页面

以下 5 个页面在浏览器页面加载阶段仅发起公共用户/菜单请求，没有发现业务 API 调用，因此标记为：**无对应后端接口，已按要求跳过。**

| 页面 | 路径 | 说明 |
|---|---|---|
| 报文管理 | `/iot/message-management` | 未发起业务 API |
| 报文监控 | `/iot/messages` | 未发起业务 API |
| 站点管理 | `/iot/stations` | 未发起业务 API |
| 协议兼容 | `/iot/protocols` | 未发起业务 API |
| 等保配置 | `/wechat-manage/security-level` | 未发起业务 API |

## 8. 构建、复测与阻塞项

### 8.1 前端构建

最后修改后执行：

```bash
cd D:/Work/Code/github/datahub-ui
npm run build
```

结果：`vite v7.3.3` 构建成功，耗时约 26.68 秒。仅剩 Sass `@import` 弃用和大 chunk 警告，没有构建错误。

### 8.2 差异格式检查

后端与前端均执行：

```bash
git diff --check
```

结果：通过。

### 8.3 后端当前构建状态

当前 shell 检查结果：

```text
command -v mvn  -> 无输出
command -v java -> 无输出
```

因此本轮无法重新执行后端编译和完整 Maven 测试，状态为 **待运行验证**。

历史 [audit-summary.json](audit-summary.json) 记录此前 `mvn test` 为 `BUILD SUCCESS`，65 项 JUnit 全部通过（`water-auth` 4 项、`water-business` 61 项）。该结果是此前证据，不是本轮当前 shell 的重跑结果。

### 8.4 待运行验证清单

| # | 待验证项 | 阻塞原因 | 需要做什么 |
|---:|---|---|---|
| 1 | 后端重新编译与完整测试 | 当前 shell 无 `mvn`、`java` | 在具备 JDK 17/Maven 的环境重跑 `mvn test` |
| 2 | 业务表初始化后的业务验证 | 演示库缺少多张业务表，多个接口业务码 500 | 初始化约定业务表后重跑列表、保存、修改、删除及数据库断言 |
| 3 | 全按钮级点击审计 | 本轮完成 65 页面导航和页面加载 API 审计，未逐页操作所有按钮 | 对查询、保存、修改、删除、导入、导出逐项操作并记录网络/数据库结果 |

## 9. 逐页面审计明细

说明：下表 API 仅列出页面加载阶段观察到的业务请求；公共请求 `sysUser/getList`、`sysUser/listResource` 不重复列出。“HTTP 200”仅表示请求层可达，不代表业务码一定为 200。

| # | 路由 | 页面 | 渲染状态 | 页面加载业务 API |
|---:|---|---|---|---|
| 1 | `/index` | 首页 | 无渲染错误 | 仅公共用户/菜单请求 |
| 2 | `/iot/device-management` | 设备管理 | 无渲染错误 | 仅公共用户/菜单请求 |
| 3 | `/sl323/striver` | 实时水情 | 无渲染错误 | GET `/sl/stRiverR/listHistoricalData` → 200 |
| 4 | `/floods/dutyUser` | 值班管理 | 无渲染错误 | GET `/ssdutyuser/staff` → 404<br>GET `/ssdutyuser/list` → 200<br>GET `/ssdutyuser/swapLogs` → 404 |
| 5 | `/datamng/sparepartsInfo` | 备品备件 | 无渲染错误 | GET `/ssSparePartsInfo/list` → 200 |
| 6 | `/sys/user` | 用户管理 | 无渲染错误 | GET `/sysUser/list` → 200 |
| 7 | `/video/device` | 设备管理 | 无渲染错误 | GET `/video/org/tree` → 200<br>GET `/video/platform/list` → 200<br>GET `/video/platform/syncLogs` → 200 |
| 8 | `/ai/knowledge` | 企业知识 | 无渲染错误 | GET `/kbapi/kb/databases` → 404 |
| 9 | `/wechat-manage/users` | 注册用户管理 | 无渲染错误 | GET `/wxadmin/user/list` → 404 |
| 10 | `/sl323/stpptn` | 实时雨情 | 无渲染错误 | GET `/sl/stPptnR/list` → 200 |
| 11 | `/wechat-manage/groups` | 用户分组管理 | 无渲染错误 | GET `/wxadmin/userTags/list` → 404 |
| 12 | `/iot/message-management` | 报文管理 | 无渲染错误 | 无业务 API，已按要求跳过 |
| 13 | `/video/ai-config` | 智能分析配置 | 异常 | GET `/vision/capabilities` → 404 |
| 14 | `/floods/emergencyPlan` | 应急预案 | 无渲染错误 | GET `/emergencyplan/list` → 200 |
| 15 | `/sys/dept` | 部门管理 | 无渲染错误 | GET `/sysDept/list` → 200 |
| 16 | `/datamng/stationFile` | 测站档案 | 无渲染错误 | GET `/ss/stcdFiles/list` → 200 |
| 17 | `/sl323/strsvr` | 水库水情 | 无渲染错误 | GET `/sl/stRsvrR/list` → 200 |
| 18 | `/datamng/stbprpb` | 测站基本信息 | 无渲染错误 | GET `/sl/stStbprpB/list` → 200 |
| 19 | `/iot/remote-control` | 召测管理 | 无渲染错误 | GET `/sl/stStbprpB/list` → 200<br>GET `/ingestion/command/stats` → 404<br>GET `/ingestion/command/logs` → 404 |
| 20 | `/wechat-manage/columns` | 栏目管理 | 无渲染错误 | GET `/wxadmin/category/listAll` → 200 |
| 21 | `/ai/retrieval` | RAG检索 | 无渲染错误 | GET `/kbapi/kb/databases` → 404 |
| 22 | `/video/dataset` | 视觉数据集 | 异常 | GET `/vision/datasets` → 404 |
| 23 | `/sys/role` | 角色管理 | 无渲染错误 | GET `/sysRole/list` → 200 |
| 24 | `/floods/dangerArea` | 山洪危险区 | 无渲染错误 | GET `/SsDangerAreaInfo/list` → 200 |
| 25 | `/video/annotate` | 图像标注 | 异常 | GET `/vision/datasets` → 404 |
| 26 | `/ai/graph` | 知识图谱推理 | 无渲染错误 | GET `/kbapi/kb/databases` → 404 |
| 27 | `/wechat-manage/articles` | 文章发布 | 无渲染错误 | GET `/wxadmin/article/list` → 200<br>GET `/wxadmin/category/listAll` → 200 |
| 28 | `/iot/messages` | 报文监控 | 无渲染错误 | 无业务 API，已按要求跳过 |
| 29 | `/sl323/stsoil` | 土壤墒情 | 无渲染错误 | GET `/sl/stSoilR/list` → 200 |
| 30 | `/sys/station` | 测站属性 | 无渲染错误 | GET `/sl/stStbprpB/list` → 200 |
| 31 | `/datamng/reservoir` | 水库扩展信息 | 无渲染错误 | GET `/ss/reservoir/getOne` → 200 |
| 32 | `/wechat-manage/menu-editor` | 公众号菜单编辑 | 无渲染错误 | GET `/wxadmin/menu/getMenu` → 200 |
| 33 | `/ai/agent` | Agent规划 | 无渲染错误 | GET `/kbapi/kb/agent/config` → 404<br>GET `/kbapi/kb/tools` → 404<br>GET `/kbapi/kb/databases` → 404 |
| 34 | `/datamng/stzqrl` | 水位流量关系 | 无渲染错误 | GET `/sl/stZqrlB/stations` → 200 |
| 35 | `/video/train` | 模型训练 | 异常 | GET `/vision/datasets` → 404 |
| 36 | `/sys/dataPolicy` | 数据策略 | 无渲染错误 | GET `/sysDataPolicy/list` → 200 |
| 37 | `/iot/stations` | 站点管理 | 无渲染错误 | 无业务 API，已按要求跳过 |
| 38 | `/sl323/stdayev` | 日蒸发量 | 无渲染错误 | GET `/stdayev/list` → 200 |
| 39 | `/ai/tools` | 调用工具 | 无渲染错误 | GET `/kbapi/kb/tools` → 404 |
| 40 | `/video/models` | 模型仓库 | 异常 | GET `/vision/models` → 404 |
| 41 | `/sl323/stestat` | 蒸发量统计 | 无渲染错误 | GET `/stestat/list` → 200 |
| 42 | `/sys/userStation` | 测站权限 | 无渲染错误 | GET `/sysRole/list` → 200 |
| 43 | `/wechat-manage/security-level` | 等保配置 | 无渲染错误 | 无业务 API，已按要求跳过 |
| 44 | `/datamng/stzvarl` | 库容关系 | 无渲染错误 | GET `/sl/stZvarlB/stations` → 200 |
| 45 | `/iot/protocols` | 协议兼容 | 无渲染错误 | 无业务 API，已按要求跳过 |
| 46 | `/datamng/strvfcch` | 河道站防洪指标 | 无渲染错误 | POST `/sl/stRvfcchB/list` → 200 |
| 47 | `/sys/userClient` | 应用权限 | 无渲染错误 | GET `/sysRolesClients/list` → 200 |
| 48 | `/video/recognize` | 在线识别 | 异常 | GET `/vision/models` → 404 |
| 49 | `/ai/chat` | 生成结果 | 无渲染错误 | GET `/kbapi/kb/threads` → 404<br>GET `/kbapi/kb/databases` → 404 |
| 50 | `/iot/thing-model` | 物模型 | 无渲染错误 | GET `/ss/iotThingModel/list` → 200 |
| 51 | `/datamng/strsvrfcch` | 库(湖)站防洪指标 | 无渲染错误 | POST `/sl/stRsvrfcchB/list` → 200 |
| 52 | `/ai/ops` | 知识运营 | 无渲染错误 | GET `/kbapi/kb/ops/expiry` → 404<br>GET `/kbapi/kb/ops/audit` → 404 |
| 53 | `/sys/client` | 单点登录 | 无渲染错误 | GET `/sysOauthClientDetails/list` → 200 |
| 54 | `/ai/eval` | 质量评测 | 无渲染错误 | GET `/kbapi/kb/eval/sets` → 404 |
| 55 | `/datamng/strsvrfsrb` | 库(湖)站汛限水位 | 无渲染错误 | POST `/sl/stRsvrfsrB/list` → 200 |
| 56 | `/sys/menu` | 菜单管理 | 无渲染错误 | GET `/sysSystem/listAll` → 200<br>GET `/sysMenu/treeList` → 200 |
| 57 | `/datamng/stsoilch` | 土壤墒情特征值 | 无渲染错误 | GET `/stsoilch/list` → 200 |
| 58 | `/sys/dict` | 字典管理 | 无渲染错误 | GET `/sysDict/list` → 200 |
| 59 | `/sys/mapBaseLayer` | 底图配置 | 无渲染错误 | GET `/ss/config/mapBaseLayer/list` → 200<br>GET `/sysSystem/listAll` → 200 |
| 60 | `/datamng/hexinzhou` | 河心州岛 | 无渲染错误 | GET `/ssHexinzhouislandInfo/list` → 200 |
| 61 | `/sys/mapLayer` | 图层配置 | 无渲染错误 | GET `/ss/config/mapLayer/list` → 200<br>GET `/sysSystem/listAll` → 200 |
| 62 | `/datamng/inferFlowConfig` | 流量计算 | 无渲染错误 | GET `/sl/stStbprpB/list` → 200<br>GET `/ss/ruleAct/list` → 200 |
| 63 | `/sys/portalConfig` | 门户参数配置 | 无渲染错误 | GET `/ss/portalConfig/list` → 200 |
| 64 | `/sys/system` | 系统管理 | 无渲染错误 | GET `/sysSystem/list` → 200 |
| 65 | `/sys/operationLog` | 操作日志 | 无渲染错误 | GET `/sysLog/list` → 200 |

## 10. 复测建议顺序

1. 在具备 JDK 17 和 Maven 的环境执行 `mvn test`，确认当前后端代码可编译且 65 项测试保持通过。
2. 使用 PostgreSQL 初始化约定的业务表，再重跑第 5.3 节中的 11 个业务码 500 接口。
3. 对 19 个缺失端点按产品范围决定：保持不实现、隐藏入口，或另行立项补齐；本轮没有擅自新增 Controller、API 或数据库表。
4. 对 65 个页面逐项执行查询、新增、修改、删除、导入、导出，记录请求参数、业务码和数据库状态，补齐按钮级证据。
5. 对系统管理中的敏感接口补充方法级 RBAC/ABAC 约束，避免仅依赖菜单隐藏。

## 11. 实时水情新增保存专项回归

- 前端调用：`POST /sl/stRiverR/batch`，Content-Type 为 `application/json`，请求体为单元素数组。
- 后端响应：`{"code":200,"message":"成功","result":1}`。
- 数据库核对：`stcd`、`tm`、`z`、`q`、`xsa`、`xsavv`、`xsmxv`、`flwchrcd`、`wptn`、`msqmt`、`msamt`、`msvmt` 均与提交值一致。
- 数据清理：临时站码 `AUDIT_TMP` 的测试记录已删除，复核 `DELETE 1`。
- 构建：后端 `mvn -pl water-business -am package -DskipTests` 成功；前端 `npm run build` 成功。
- 页面点击限制：当前 Browser 面板未附加原生视口，无法执行真实表单点击；本轮不将接口级回归冒充为按钮级 UI 回归。
- 仍未修复的实时水情操作：前端删除、批量删除、导出仍指向不存在的 `/stRiverR/delete`、`/stRiverR/deleteMultiple`、`/stRiverR/exportData`；按既有约束没有新增后端接口，这些按钮不能标记为可用。

## 12. 阶段性说明（2026-11-27）

本轮没有把缺失接口伪装成成功，也没有把 HTTP 200 直接等同于业务通过。当前可以确认的是：**已有前端与已有后端之间明确的契约问题已完成修复并复测；实时水情新增保存已通过真实接口和数据库回归；19 个前端已调用但后端不存在的端点已如实记录；5 个无业务接口调用的页面已按要求跳过；其余业务表初始化后的验证和全按钮级审计仍待完成。**

## 13. 逐界面新增、修改、删除、查询、导入、导出回归（2026-11-30）

### 13.1 最终结果与统计口径

本节使用真实 PostgreSQL、Redis、认证令牌和 HTTP 请求模拟页面操作。写操作使用 `AUDIT_` 隔离数据，并在请求后核对数据库；导出检查 HTTP 状态、Content-Type、字节数、文件头和 SHA-256；测试后执行清理 SQL。

| 测试集 | pass | skip | blocked | fail | 其中真实业务通过 |
|---|---:|---:|---:|---:|---:|
| `core` | 9 | 0 | 0 | 0 | 9 |
| `permissions-operator` | 3 | 0 | 0 | 0 | 3 |
| `permissions-viewer` | 2 | 0 | 4 | 0 | 2 |
| `water-core` | 31 | 0 | 3 | 0 | 29 |
| `iot-wechat-video` | 77 | 40 | 3 | 0 | 22 |
| `system` | 32 | 0 | 15 | 0 | 32 |
| `water-remaining` | 24 | 0 | 61 | 0 | 0 |
| `imports` | 3 | 0 | 7 | 0 | 2 |
| **合计** | **181** | **40** | **93** | **0** | **99** |

必须区分以下口径：

- **99 项真实业务通过**：请求、业务码、数据库状态或导出文件符合预期。
- **82 项 pass 仅表示缺失/不支持符合预期**：真实收到 404 或 405，确认前端已调用的接口不存在或方法不支持；不代表新增、修改、删除、导入、导出功能正常。
- **40 项 skip**：无对应后端接口，已按要求跳过，未新增 Controller、API 或数据表。
- **93 项 blocked**：83 项受缺表/缺列阻塞，8 项为预期的权限或管理员保护拒绝，2 项依赖外部公众号菜单能力；均未标记为业务通过。
- **0 项 fail**：仅表示本轮测试断言没有失败，不表示所有页面功能已可用。

证据文件：

- [功能测试运行器](../scripts/functional-action-audit.mjs)
- [core 结果](functional-action-results-core.json)
- [operator 权限结果](functional-action-results-permissions-operator.json)
- [viewer 权限结果](functional-action-results-permissions-viewer.json)
- [水文核心结果](functional-action-results-water-core.json)
- [物联网/公众号/视频结果](functional-action-results-iot-wechat-video.json)
- [系统管理结果](functional-action-results-system.json)
- [剩余水文及灾害页面结果](functional-action-results-water-remaining.json)
- [真实 XLSX 导入结果](functional-action-results-imports.json)

### 13.2 真实账号 RBAC / ABAC 回归

修正了逐操作测试运行器的账号切换逻辑：每个用例可按 `username/password` 使用独立令牌，不再默认沿用管理员。早期未正确切换账号的权限用例结果不作为最终证据；受影响期间误建的 `AUDIT_DENIED` 用户已删除，`viewer` 账号及部门、角色关联已恢复。

| 账号 | 真实请求 | 最终结果 |
|---|---|---|
| `operator` | 查询授权菜单 | 包含曲线和视频菜单，不包含用户、角色、部门管理菜单 |
| `operator` | 查询水位流量曲线、视频组织树 | 均返回业务码 200 |
| `viewer` | 查询授权菜单、水位流量曲线 | 仅返回授权菜单和 A 站点曲线数据 |
| `viewer` | 视频组织树、用户列表、新增用户、删除用户 | 4 项均真实返回 HTTP 403 / 业务码 403 |
| `admin` | 删除 admin 用户、批量删除 admin、删除管理员角色、批量删除管理员角色 | 4 项均按预期拒绝，admin 和演示角色保留 |

回归后数据库复核：`viewer` 状态为启用，`ur_viewer`、`ud_viewer` 均存在，`AUDIT_DENIED` 不存在。

### 13.3 本轮修复并验证的问题

| 问题 | 修复 | 验证结论 |
|---|---|---|
| 数据策略预览查询不存在的 `hnnm` 列 | `SysDataPolicyDao.xml` 两处查询改为 `NULL AS hnnm`，不修改数据库结构 | `policy-preview` 真实返回 `valid:true`、`count:1`、`stcd:A` |
| Excel 监听器为 raw 类型，用户/单位导入无法可靠收集数据 | `ExcelListener` 改为泛型实现 | 用户导入真实落库；单位导入进入业务层后因缺表阻塞 |
| 用户导入未真正落库 | 复用 `insertSysUser`，校验用户名、密码、部门、角色，BCrypt 加密并建立关联 | 2 个真实 XLSX 用户导入成功，返回 `result:2`，导入账号可登录 |
| 用户导入成功数按用户+部门+角色写入行数计算 | 改为按成功导入的用户数计数 | 2 个用户返回 2，不再返回 6 |
| 日蒸发单删缺少时间参数、后端条件不完整 | 前端发送 `stcd/tm`；后端校验并同时按测站和时间删除 | 已打包；缺 `st_dayev_r`，数据库行为仍待运行验证 |
| 危险区导入把第一条真实数据当表头并误删 | 校验真实第 1 行中文表头，删除 `remove(0)` | 错误表头被拒绝；正确模板进入业务层后因缺表阻塞 |
| 权限测试未真正使用 operator/viewer | 运行器支持逐用例账号，权限用例补齐真实账号 | operator 3 项通过；viewer 2 项通过、4 项预期拒绝 |
| 二进制证据不足以识别异常响应 | 记录响应 URL、Content-Disposition、字节数、文件头和 SHA-256 | 最终导出及异常响应可追溯 |

### 13.4 真实 XLSX 导入验证

8 个 XLSX 样例均由 `office-excel` 创建、编辑、保存并回读，未使用其他库伪造。样例目录：[import-fixtures](import-fixtures)。

| 样例 | 接口 | 结果 |
|---|---|---|
| `users.xlsx` | `POST /sysUser/importExcel` | 2 个用户落库；密码为 BCrypt；部门、角色关联正确；导入账号登录成功；清理后用户及关联为 0 |
| `offices.xlsx` | `POST /sysOffice/importExcel` | 缺 `ss_sys_office`，blocked |
| `dayev.xlsx` | `POST /stdayev/importExcel` | 缺 `st_dayev_r`，blocked |
| `estat.xlsx` | `POST /stestat/importExcel` | 缺 `st_estat_r`，blocked |
| `soilch.xlsx` | `POST /stsoilch/importExcel` | 缺 `st_soilch_b`，blocked |
| `danger.xlsx` | `POST /ss/dangerAreaInfo/importExcel` | 正确中文表头通过格式校验；缺 `ss_dangerarea_info`，blocked |
| `spareparts.xlsx` | `POST /ss/sparepartsInfo/importExcel` | 缺 `ss_spareparts_info`，blocked |
| `islands.xlsx` | `POST /ss/hexinzhouislandInfo/importExcel` | 缺 `ss_hexinzhouisland_info`，blocked |

补充边界验证：

- 使用错误表头上传危险区导入接口，真实返回 `success:0` 和“导入文件格式错误”，PASS。
- `POST /stsoil/importExcel` 真实返回 404，确认前端已调用但后端缺失；该 pass 不代表土壤导入可用。

### 13.5 查询、导出及写操作证据

- 真实通过：门户配置 CRUD、物模型 CRUD、公众号用户/分组/栏目/文章 CRUD、文章附件上传、视频组织/平台/数据集/标注/训练/模型/识别相关已有接口、用户/部门/角色/菜单/系统/数据策略 CRUD、实时水情保存、测站查询删除、曲线查询新增修改删除导入导出等。
- 写操作均使用隔离数据，数据库核对和清理结果保存在对应 JSON 的 `databaseCheck`、`cleanup` 字段。
- 导出用例不仅检查 HTTP 200，还检查响应类型、非空字节数和 XLSX 文件头；结果保存在 `contentType`、`binaryBytes`、`signatureHex`、`sha256` 字段。
- 用户响应不包含密码哈希；管理员用户和管理员角色删除保护均真实生效。

### 13.6 阻塞项与不能宣称通过的功能

1. **缺表/缺列 83 项**：包括单位、字典、OAuth 客户端、部分角色权限、操作日志、雨情、水库水情、土壤墒情、日蒸发、蒸发统计、土壤特征值、防洪指标、汛限水位、河心洲岛、备品备件、危险区、应急预案、测站附件、值班人员、流量规则等。`st_stbprp_b` 另缺 `hnnm` 列，阻塞 3 项测站新增/修改。本轮没有擅自改 schema。
2. **预期拒绝 8 项**：viewer 的 4 项越权请求和 admin/管理员角色的 4 项删除保护。blocked 表示“已按预期拒绝”，不是功能失败。
3. **外部依赖 2 项**：公众号菜单查询、发布依赖外部公众号配置和能力，当前不能验证。
4. **日蒸发复合主键风险**：实体仍将 `stcd` 标注为 `@TableId`，批量删除按测站列表执行，修改使用 `updateById`。在真实表结构未确认前，不能保证只影响选中时间点，可能影响同站历史记录；本轮未扩大修改范围，数据库初始化后必须优先复核。
5. **页面按钮级 UI 验证**：Qoder Browser 仍报 `NATIVE_BROWSER_VIEWPORT_UNAVAILABLE`。本轮完成的是认证 HTTP 操作模拟，不是真实指针点击、表单输入和截图验收；没有使用脚本点击绕过原生视口限制。

### 13.7 异常响应复现说明

一次完整回归中，`POST /stsoil/save` 曾记录为 HTTP 200、2,764 字节、XLSX 文件头。后端重启后，该路径隔离请求稳定返回 HTTP 404；修正测试运行器后的完整顺序回归再次返回 404。未发现对应 Controller，也没有新增接口或放宽断言。该异常未再复现，最终结果以真实 404 为准，但不据此宣称土壤墒情保存功能可用。

### 13.8 清理与最终状态

- 全库逐表扫描 `AUDIT_`：无残留业务记录。
- 公众号附件元数据已清理；确认无元数据引用的 5 个审计上传文件已删除。
- `test-reports/AUDIT_article-upload.txt` 作为可复跑的测试输入保留。
- 8 个真实 XLSX 样例保留在 `test-reports/import-fixtures`。
- 后端使用 PostgreSQL `dev` profile 运行于 `http://127.0.0.1:15010`；前端开发服务运行于 `http://127.0.0.1:5173`。
- 演示账号：`admin/admin123`、`operator/operator123`、`viewer/viewer123`。
- 本轮未提交、未推送，未新增缺失接口或业务表，未修改现有页面布局和 UI 样式。

### 13.9 构建与自动化测试

- 前端生产构建：`datahub-ui` 执行 `npm run build` 成功。
- 后端打包：使用 JDK 17 执行 `mvn -o -pl water-business -am -DskipTests package` 成功；`water-auth` 保持 Java 8 兼容目标。
- 后端完整测试命令：

```bash
JAVA_HOME=D:/Work/jdk-17.0.18 D:/Work/apache-maven-3.9.16/bin/mvn -o -pl water-business -am test
```

- 最终结果：`BUILD SUCCESS`，耗时 2 分 03 秒。
- 测试数量：`water-auth` 4 项，`water-business` 61 项，共 **65 项**；Failures 0、Errors 0、Skipped 0。
- 测试覆盖包括认证令牌生命周期、RBAC/ABAC、ABAC 策略执行、用户缺陷复现、公众号配置及附件、缓存键冲突、排序 SQL 注入防护、规则树更新、上传路径穿越防护、标签接口和测站数据范围。

自动化测试通过不代表数据库中缺失的业务表、外部公众号依赖或浏览器按钮级操作已经验证；这些限制仍以 13.1 和 13.6 节为准。

