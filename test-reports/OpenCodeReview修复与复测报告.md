# OpenCodeReview 修复与复测报告

- 审查日期：2026-11-27
- 仓库：`D:\Work\Code\my\water-platform`
- 实际使用的 Skill：`open-code-review-delegate`
- 实际 CLI：`open-code-review v1.14.4 (d4f568f7)`
- 模式：Delegate / workspace
- 自定义规则：`test-reports/opencodereview-rules.json`
- 编译目标：Java 8 API（JDK 17.0.18 + Maven `--release 8`）

## 1. 结论

本轮实际调用了 OpenCodeReview Delegate 的 `preview` 和 `rule` 命令，并依据返回的规则完成差异审查、自动修复和复测。修复覆盖认证安全、ABAC 数据范围、SQL 排序注入、文件路径穿越、微信业务、空值/NPE、异常处理、Java 8 兼容和 DataX 脚本安全。

最终完整复测结果：

- Maven：`BUILD SUCCESS`
- JUnit：65 项，0 failure，0 error，0 skipped
  - `water-auth`：4 项
  - `water-business`：61 项
- DataX 模拟：3 个场景全部通过
- 微信用户站点差集查询：H2 真实 SQL 测试通过
- 消息人员空输入：Mockito 测试通过
- ABAC：RBAC、站点范围、跨站写操作测试通过

需要明确说明：当前 370 个可审查文件的完整 OCR 工作区复审没有全部完成。五个复审分组因模型服务额度中断（HTTP 403），因此不能声称 370/370 已完成。本轮另对 31 个最终关键修复文件执行了最新的 OCR `rule` 生成和主代理逐文件复审。

## 2. 实际执行的命令

环境准备：

```bash
export JAVA_HOME='/d/Work/jdk-17.0.18'
export PATH="$JAVA_HOME/bin:/d/Work/apache-maven-3.9.16/bin:$PATH"
```

OpenCodeReview：

```bash
ocr delegate preview --format json --repo /d/Work/Code/my/water-platform
ocr delegate rule --format json --repo /d/Work/Code/my/water-platform \
  --rule test-reports/opencodereview-rules.json <文件列表>
```

最终预览排除了审查证据自身和构建产物：

```bash
ocr delegate preview --format json --repo /d/Work/Code/my/water-platform \
  --exclude 'test-reports/**,scripts/**,**/target/**'
```

构建与测试：

```bash
mvn clean test
mvn -pl water-business -am \
  -Dtest=SysUserDefectReproductionTest,WxUserStationsQueryTest,BasicRbacAbacIntegrationTest,MergedModulesCompatibilityTest,PlatformSchedulingConfigTest,SchedulerConditionsTest,AbacPolicyEnforcementTest \
  -Dsurefire.failIfNoSpecifiedTests=false test
mvn test
```

DataX：

```bash
bash test-reports/run-datax-audit.sh
```

## 3. 文件范围与 OCR 覆盖

最终 workspace 预览统计：

| 项目 | 数量 |
|---|---:|
| 总文件 | 472 |
| 可审查文件 | 370 |
| 排除文件 | 102 |
| 新增行 | 80,255 |
| 删除行 | 798 |

完整预览清单：`test-reports/ocr-workspace-preview-final.json`。

覆盖情况必须区分记录：

1. 第一轮历史审查：308/308 文件完成。
2. 此前最终复核：86 项全部完成，无跳过。
3. 本轮完整工作区尝试：第 5 组 61/61 完成，其余 5 组因 `inference.remoteChat.stream failed (403): Billing daily count exceeded` 中断。
4. 最新关键修复 delta：31 个文件生成 5 组规则，并由主代理完成逐文件差异复审。
5. 中断分组没有标记为 reviewed，也没有计入已完成覆盖率。

最新 delta 规则证据：`test-reports/ocr-final-delta-rules.json`。

## 4. 已修复问题

### 4.1 认证、Security 与 ABAC

涉及文件：

- `water-auth/src/main/java/com/bixww/auth/basic/component/JwtAuthenticationTokenFilter.java`
- `water-auth/src/main/java/com/bixww/auth/basic/component/RestAuthenticationEntryPoint.java`
- `water-auth/src/main/java/com/bixww/auth/basic/component/RestfulAccessDeniedHandler.java`
- `water-auth/src/main/java/com/bixww/auth/basic/config/SecurityConfig.java`
- `water-auth/src/main/java/com/bixww/auth/basic/service/LoginTokenRedisService.java`
- `water-auth/src/main/java/com/bixww/auth/basic/util/JwtTokenUtil.java`
- `water-auth/src/main/java/com/bixww/secure/util/JwtTokenUtil.java`
- `water-auth/src/main/java/com/bixww/secure/util/SecurityUtils.java`
- `water-auth/src/main/java/com/bixww/auth/spi/AuthenticationAuditService.java`
- `water-business/src/main/java/com/bixww/auth/adapter/AuthenticationAuditAdapter.java`
- `water-business/src/main/java/com/bixww/secure/abac/config/DataScopeAutoConfiguration.java`
- `water-business/src/main/java/com/bixww/secure/abac/interceptor/DataScopeFilter.java`
- `water-business/src/main/java/com/bixww/secure/abac/interceptor/DataScopeInterceptor.java`
- `water-business/src/main/java/com/bixww/secure/abac/engine/DefaultPolicyEvaluator.java`
- `water-business/src/main/java/com/bixww/secure/abac/engine/PolicyExpressionParser.java`

关键修复：

- DataScope 拦截签名改为实际会执行的 MyBatis 四参数 `Executor.query`。
- 不再反射修改共享 `BoundSql.sql`，改为克隆 `MappedStatement` 并替换 `Invocation.args[0]`。
- 克隆时保留 `additionalParameters`，避免动态 SQL 参数丢失。
- 对数据范围查询禁用 SQL 缓存，避免不同用户复用同一份结果。
- Web 请求缺少数据范围上下文时按无权限返回空结果；内部无请求上下文调用保持原行为。
- 无效策略、非法表达式按无权限处理，不能扩大为通配权限。
- Security 过滤器顺序调整为先执行 Security，再执行 ABAC。
- Token 生命周期、审计适配和统一安全工具保持原接口。

### 4.2 数据范围写操作

涉及文件：

- `water-business/src/main/java/com/bixww/ss/service/impl/SsMessageConfigServiceImpl.java`
- `water-business/src/main/java/com/bixww/ss/dao/SsMessageConfigDao.java`
- `water-business/src/main/java/com/bixww/ss/service/impl/SsStcdFilesServiceImpl.java`
- `water-business/src/main/java/com/bixww/ss/mapper/SsStcdFilesMapper.java`
- `water-business/src/main/java/com/bixww/sl/service/impl/StZqrlBServiceImpl.java`
- `water-business/src/main/java/com/bixww/sl/service/impl/StZvarlBServiceImpl.java`

关键修复：

- 消息配置的修改、删除、新增和批量新增先校验站点范围。
- 测站附件的保存、修改、删除和批量删除先校验站点范围。
- 数据库记录删除成功后才删除物理文件。
- 物理文件删除限制在 canonical 下载目录内，阻止目录穿越。
- 水位、流量和关系曲线写操作保留原 Mapper 方法，同时阻止跨站写入。
- 查询继续使用 `@DataScope`，未改变接口路径和参数结构。

### 4.3 SQL 注入、别名和缓存键

涉及文件：

- `water-business/src/main/java/com/bixww/sl/util/SqlSortUtils.java`
- `water-business/src/main/java/com/bixww/sl/dao/StSoilRDao.java`
- `water-business/src/main/java/com/bixww/sl/service/impl/StSoilRServiceImpl.java`
- `water-business/src/main/java/com/bixww/sl/service/impl/StStbprpBServiceImpl.java`
- `water-business/src/main/java/com/bixww/sl/service/impl/StZqrlBServiceImpl.java`
- `water-business/src/main/java/com/bixww/sl/service/impl/StZvarlBServiceImpl.java`
- `water-business/src/main/resources/persistence/dao/sl/StZqrlBDao.xml`
- `water-business/src/main/resources/persistence/dao/sl/StZvarlBDao.xml`

关键修复：

- `orderBy` 只允许明确列白名单，`orderType` 只允许 `ASC` / `DESC`。
- 多表 SQL 使用明确表别名，修复子查询和排序字段引用错误。
- 非法排序输入不再进入 `${...}` SQL 片段。
- 缓存键加入站点类型、排序方向和数据范围，修复不同查询错误复用缓存。

### 4.4 微信、公众号和消息

涉及文件：

- `water-business/src/main/java/com/bixww/weixin/service/impl/WxAccountServiceImpl.java`
- `water-business/src/main/java/com/bixww/weixin/service/impl/MsgTemplateServiceImpl.java`
- `water-business/src/main/java/com/bixww/weixin/service/MsgReplyService.java`
- `water-business/src/main/java/com/bixww/weixin/service/impl/MsgReplyServiceImpl.java`
- `water-business/src/main/resources/persistence/dao/com/bixww/weixin/dao/WxUserStationsDao.xml`
- `water-business/src/main/java/com/bixww/ss/service/impl/SsMessagePersonServiceImpl.java`
- `water-business/src/main/java/com/bixww/ss/mapper/SsMessageMailMapper.java`
- `water-business/src/main/resources/database/sql/ss_wechat.sql`

关键修复：

- 公众号 secret、token、AES key 的空值或 `******` 不再覆盖数据库中的旧凭据。
- 模板消息接口先校验并使用请求中的 appid，避免默认账号切换错误。
- 未知微信回复类型不再静默上报成功；自动回复在排队前拒绝非法规则。
- `listDiffStation` 子查询别名由错误的 `wxuser` 修正为 `userstations`，按用户查询不再产生 SQL 错误。
- 消息人员批量打标/取消打标对 null DTO、空 ids 返回 0，不再触发 NPE。
- 邮件空 ID 批量删除返回 0，不再误报删除 1 条。
- 初始化 SQL 的保留字 `desc` 改为 `"desc"`，用户站点表名与运行映射统一为 `SS_USERS_STATIONS`；未擅自修改其他字段。

### 4.5 文件、NC、Excel 与异常处理

涉及文件：

- `water-business/src/main/java/com/bixww/meteo/controller/MeteoNcController.java`
- `water-business/src/main/java/com/bixww/ss/controller/SsGridsetController.java`
- `water-business/src/main/java/com/bixww/ss/service/impl/SsSparePartsInfoServiceImpl.java`
- `water-business/src/main/java/com/bixww/ss/service/impl/SsHexinzhouislandInfoServiceImpl.java`

关键修复：

- NC 解析路径必须是规则目录内的普通 `.nc` 文件，canonical 校验阻止目录穿越。
- Gridset 上传文件名和保存路径限制在上传目录内。
- Excel 导入 `IOException` 不再被吞掉，改为抛出带原因的 `IllegalStateException`。
- Excel 空名称/空 ID 比较改为 `Objects.equals`，消除明确 NPE。
- 未修改导入字段、返回结构、业务公式或接口路径。

### 4.6 Java 8 兼容

涉及文件：

- `pom.xml`
- `water-business/pom.xml`
- `water-business/src/main/java/com/bixww/threshold/service/BasinStationCountService.java`
- `water-auth/src/main/java/com/bixww/auth/spi/LoginAuditRecord.java`
- `water-auth/src/main/java/com/bixww/auth/spi/OAuthClientDetails.java`

关键修复：

- 根 POM 和 business POM 的编译 release 统一为 8。
- Java 16 record 改为等价的 Java 8 final 类，保留字段、构造器、访问器、`equals`、`hashCode` 和 `toString`。
- `Map.entry` 改为 Java 8 可用的 `AbstractMap.SimpleImmutableEntry`。
- 未修改 Maven 已有依赖版本。

### 4.7 DataX 增量同步脚本

涉及文件：

- `water-business/src/main/resources/scripts/shell/datax_incremental_sync.sh`
- `test-reports/run-datax-audit.sh`

关键修复：

- 七个数据库/DataX 配置全部通过环境变量注入，不在脚本中硬编码。
- 使用 Python `json.dump` 生成任务，密码中的引号和反斜杠不会破坏 JSON。
- 增加 `set -u` 和 `umask 077`，保护含凭据的临时文件。
- 任一表同步失败返回非零，状态文件不推进；下次从原时间继续。
- 成功后状态文件推进到本次结束时间。

## 5. 关键修复前后差异

| 问题 | 修复前 | 修复后 |
|---|---|---|
| ABAC 普通查询 | 六参数拦截签名不覆盖普通查询，可能绕过数据范围 | 四参数拦截，克隆 `MappedStatement` 后追加站点条件 |
| 数据范围缓存 | 可能复用其他用户查询结果 | 数据范围 SQL 禁用缓存 |
| Web 缺少范围 | null 可能被视为不限制 | Web 请求按无权限返回空结果 |
| 排序注入 | `${orderBy}` / `${orderType}` 可进入 SQL | 列白名单 + ASC/DESC 白名单 |
| 微信站点差集 | 子查询引用不存在的 `wxuser` 别名 | 使用 `userstations.user_id`，H2 测试通过 |
| 消息人员空输入 | null DTO 或空 ids 触发 NPE | 返回 0 且不访问数据库 |
| 邮件空 ID 删除 | 空集合误报删除 1 条 | 返回 0 |
| 公众号凭据更新 | 空值或掩码可覆盖旧 secret/token/AES key | 保留旧凭据 |
| NC 解析 | 可解析规则目录外文件 | canonical 目录限制 + 普通 `.nc` 文件校验 |
| Excel 导入 | 吞掉 `IOException`，空值比较可 NPE | 抛出带原因异常，使用 `Objects.equals` |
| Java 8 | record、`Map.entry` 不兼容 | 等价 final 类、Java 8 Entry |
| DataX | 配置硬编码、失败处理不足、临时文件权限过宽 | 环境变量、失败不推进状态、`umask 077` |

## 6. 编译与测试结果

### 6.1 Maven

最终通过日志：`test-reports/maven-full-retest-final.log`

```text
Tests run: 65, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
Total time: 03:09 min
```

第一次 `mvn clean test` 曾出现部分类在测试运行时找不到的暂时性异常，日志为 `test-reports/maven-java8-clean-test-final.log`，该次结果没有作为最终通过结果。随后定向复测 26 项全部通过，完整复测 65 项全部通过。

定向复测日志：`test-reports/maven-targeted-retest.log`。

### 6.2 JUnit 套件

| 模块 | 套件 | 测试数 | 失败 | 错误 | 跳过 |
|---|---|---:|---:|---:|---:|
| water-auth | BasicTokenLifecycleTest | 2 | 0 | 0 | 0 |
| water-auth | DynamicSecurityMetadataSourceTest | 2 | 0 | 0 | 0 |
| water-business | ArticleAttachmentLinkTest | 2 | 0 | 0 | 0 |
| water-business | MessageConfigUpdateIntegrationTest | 3 | 0 | 0 | 0 |
| water-business | MsgReplyValidationTest | 2 | 0 | 0 | 0 |
| water-business | RiverCacheKeyCollisionTest | 1 | 0 | 0 | 0 |
| water-business | RiverOrderSqlInjectionIntegrationTest | 2 | 0 | 0 | 0 |
| water-business | RsvrCacheKeyCollisionTest | 1 | 0 | 0 | 0 |
| water-business | RuleTreeUpdateTest | 2 | 0 | 0 | 0 |
| water-business | SsGridsetUploadTraversalTest | 1 | 0 | 0 | 0 |
| water-business | SsMessageMailDeleteTest | 3 | 0 | 0 | 0 |
| water-business | SsMessagePersonBatchTest | 2 | 0 | 0 | 0 |
| water-business | SsTagEndpointIntegrationTest | 8 | 0 | 0 | 0 |
| water-business | SysUserDefectReproductionTest | 4 | 0 | 0 | 0 |
| water-business | WxAccountSecurityTest | 3 | 0 | 0 | 0 |
| water-business | WxUserStationsQueryTest | 1 | 0 | 0 | 0 |
| water-business | BasicRbacAbacIntegrationTest | 3 | 0 | 0 | 0 |
| water-business | MergedModulesCompatibilityTest | 3 | 0 | 0 | 0 |
| water-business | PlatformSchedulingConfigTest | 2 | 0 | 0 | 0 |
| water-business | DailyStatsScheduleServiceTest | 1 | 0 | 0 | 0 |
| water-business | SchedulerConditionsTest | 5 | 0 | 0 | 0 |
| water-business | AbacPolicyEnforcementTest | 8 | 0 | 0 | 0 |
| water-business | CurveDataScopeServiceTest | 4 | 0 | 0 | 0 |

机器可读汇总：`test-reports/audit-summary.json`。

### 6.3 DataX

日志：`test-reports/datax-audit.log`

```text
PASS missing environment variables fail closed
PASS success generates three valid jobs, preserves special-character passwords, advances state
PASS failed job returns nonzero and does not advance state
All DataX script simulations passed
```

测试使用独立临时目录和模拟 DataX，不连接生产数据库，不写入业务数据。H2 集成测试使用 `audit` profile，并在 `@BeforeEach` / `@AfterEach` 清理本轮测试行。

## 7. 第二次审查结果

- 第二轮 Delegate 审查已实际执行，最终关键 delta 生成 5 组规则。
- 第二轮继续发现并修复了邮件空 ID 删除、微信站点查询错误别名、消息人员空 DTO NPE、Excel 空值 NPE 和 DataX 临时文件权限问题。
- 修复后重新生成 OCR 规则，并完成 31 个关键文件的主代理逐文件复审。
- 全量 OCR 工作区复审仍有 5 组因服务额度中断，不能标记为完成。
- 未将任何中断项、未执行的真实数据库/服务测试或未验证的部署兼容性标记为通过。

## 8. 未修复问题与人工确认项

以下问题因涉及业务语义、数据库结构、返回结构或部署约束，未擅自修改：

1. `SsDangerAreaInfoDao.xml` 的 1/3 与 3/6 小时间隔重叠并取 MAX，需确认预警阈值业务语义。
2. `SsDangerareaWarnDao.xml` 仅 update、空值跳过，新增和清空阈值语义需确认。
3. 多公众号 Cookie 中 appid 的成员资格规则需确认。
4. 新增气象、视频、公众号管理接口应使用的 RBAC 角色需由权限负责人确认。
5. `ss_wechat.sql` 使用 PostgreSQL 语法，而默认 dev 配置使用 SQL Server，目标数据库需确认。
6. 真实 Java 8 JVM 与 GeoTools 32.3 等依赖的运行时兼容性仍需在部署环境验证。
7. MQTT 设备协议报文中的设备密码是否可调整，需设备协议负责人确认。
8. Article 列表 N+1 查询保持原状。
9. `SsSparePartsInfoServiceImpl` 每页导入扫描全表，仍有性能风险。
10. `SsHexinzhouislandInfoServiceImpl` 每个 Excel 行调用一次 `mapper.list()`，仍有 N+1 性能风险。
11. `SsHexinzhouislandInfoServiceImpl` 返回 Map 缺少 `successCount`；按要求保留原返回结构。
12. `WxUserStationsServiceImpl` 订阅采用先查后插，`SS_USERS_STATIONS` 无 `(user_id, stcd)` 唯一约束；按要求未修改数据库结构。
13. DataX 部署必须提供七个环境变量，部署配置需人工补齐。
14. 五个 OCR 复审分组因 403 额度中断，完整 370 文件覆盖仍待额度恢复后补审。

## 9. 依赖披露与限制

- 未修改任何已有 Maven 依赖版本。
- 为回归测试新增 test scope：`spring-security-test`、`h2`。
- 为原有合并源码 `MinioConfig` / `MinioUtils` 的编译新增 compile scope：`io.minio:minio:7.1.4`。
- MinIO 源码在本轮审查前已存在于工作区，但 POM 依赖声明是本轮新增。按照“未经允许不引入新依赖”的约束，该 compile scope 变更仍必须由项目负责人明确确认；本报告不将其视为已获批准。
- 未修改数据库结构、接口路径、原方法参数和返回结构、权限模型、定时任务配置、水文计算公式、闸门控制、调度规则或预警阈值。
