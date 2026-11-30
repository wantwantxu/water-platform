# OpenCodeReview Delegate 最终审查报告

生成日期：2026-11-30
审查模式：OpenCodeReview delegate（宿主模型逐文件审查）

## 1. 覆盖与产物

| 项目 | 结果 |
|---|---|
| 有效批次 | 14（01–08、09a、09b、09c、10–12） |
| 预览文件 | 713 |
| 已审查文件 | 713 |
| 跳过文件 | 0 |
| 覆盖率 | 100% |
| 缺失 / 重复 / 意外文件 | 0 / 0 / 0 |
| OCR findings | 69 |

原始失败批次 batch-09 由 09a/09b/09c 替代，不计入最终覆盖。原始批次结果保持不变，保存在 `test-reports/ocr-delegate-raw-2026-11-30/`；聚合 findings 保存在 `test-reports/ocr-delegate-findings-2026-11-30.json`；覆盖核验保存在 `test-reports/ocr-delegate-coverage-2026-11-30.json`。

## 2. 宿主核验结论

OCR 评论是待核验声明，不等同于运行时复现。本轮以当前源码、调用链和测试证据核验；未实际运行的外部链路不宣称通过。

| 分类 | 数量 |
|---|---:|
| 历史证据待更新 | 11 |
| 已确认并修复 | 43 |
| 已确认，需人工决策 | 14 |
| 部分修复，需人工决策 | 1 |

已修复项均保持 Java 8 字节码目标（class major version 52）。高风险未决项集中在服务间认证信任边界、缺失功能权限、SMS 验证码流程和租户鉴权，未猜测新增权限码或数据库字段。

## 3. 重要行为变化

以下变化来自工作区 diff，不代表缺陷；调用方和部署配置需要特别注意：

- 默认认证模式改为 `basic`；JWT 配置键由 `platform.jwt.*` 移至 `jwt.*`；动态数据源启用 `strict: true`。
- 单位导入和用户导入由“只解析不落库”改为校验后实际写入数据库。
- 菜单查询返回隐藏详情页/按钮权限项，并新增 `view_path` 响应字段。
-  Basic/OAuth2 自动配置按认证模式条件注册；业务 ABAC 默认启用，缺失数据范围上下文的受限 Web 查询返回空结果。
- 日蒸发删除按 `stcd` 加可选 `tm` 执行；DataX 脚本移除内置凭据并改为环境变量注入。
- OCR 快照中的“无条件 PKCE”和“insertList 双参数破坏 API”已在后续修复中回退/恢复，不属于当前最终行为。

## 4. 逐项核验

| # | 级别 | 文件:行 | 状态 | 宿主核验与处理 |
|---:|---|---|---|---|
| 1 | medium | test-reports/endpoint-inventory.json:9-10 | 历史证据待更新 | 旧 endpoint-inventory 快照；audit_endpoints.py 已修复路径解析，但 Python 不可用，旧清单未重生成。 |
| 2 | medium | test-reports/endpoint-inventory.json:14344-14609 | 历史证据待更新 | 旧 endpoint-inventory 未记录权限注解；当前源码已有注解，旧清单需重生成。 |
| 3 | medium | test-reports/endpoint-inventory.json:5180-14609 | 历史证据待更新 | 旧清单类型/参数/调用链过期；解析脚本已修复，但旧快照未重生成。 |
| 4 | medium | test-reports/endpoint-inventory.json:11677-11682 | 历史证据待更新 | 旧清单参数解析损坏；解析脚本已修复，但旧快照未重生成。 |
| 5 | low | test-reports/endpoint-inventory.json:46-19469 | 历史证据待更新 | 旧清单泛型/多行签名解析错误；解析脚本已修复，但旧快照未重生成。 |
| 6 | low | test-reports/endpoint-inventory.json:19319-19471 | 历史证据待更新 | 旧清单仍含 water-auth 路径与过期行号；不得把历史路径伪装为当前路径。 |
| 7 | medium | test-reports/http-anonymous-results.json:1-1 | 历史证据待更新 | 匿名访问结果仅覆盖旧清单 558/725，缺少时间、服务地址与清单哈希，不能作为当前完整证据。 |
| 8 | low | test-reports/http-anonymous-results.json:18748-18928 | 历史证据待更新 | 旧匿名结果仍含 water-auth 路径，属于历史快照定位问题。 |
| 9 | medium | common-auth-oauth/src/main/java/com/bixww/auth/oauth/component/CustomOpaqueTokenIntrospector.java:60-74 | 已确认并修复 | 令牌内省失败改为抛出 InvalidBearerTokenException，不再返回 null。 |
| 10 | medium | scripts/audit_database.py:25-35 | 已确认并修复 | 实体字段扫描排除 static/final/transient。 |
| 11 | medium | scripts/build_audit_report.py:93-123 | 已确认并修复 | 测试聚合模块清单已更新为 common-auth-basic、common-auth-oauth、water-business。 |
| 12 | low | scripts/build_audit_report.py:101-107 | 已确认并修复 | JUnit 状态判定已识别 skipped 节点。 |
| 13 | low | water-business/src/main/java/com/bixww/cms/controller/ArticleController.java:39-43 | 已确认并修复 | 文章详情参数已增加 @Validated，使 @NotEmpty 生效。 |
| 14 | high | common-auth-oauth/src/main/java/com/bixww/auth/oauth/component/SecurityInnerAspect.java:55-58 | 已确认，需人工决策 | 高风险：@Inner 仍信任可伪造 from:Y。需要网关身份、mTLS 或 client credentials 等可信服务间认证方案，不能以请求头单独作为安全边界。 |
| 15 | medium | common-auth-oauth/src/main/java/com/bixww/auth/oauth/endpoint/TokenEndpoint.java:139-142 | 已确认并修复 | check_token 只序列化 access token 响应，不返回 refresh token。 |
| 16 | medium | water-business/src/main/java/com/bixww/ss/service/impl/SsStationKServiceImpl.java:26-27 | 已确认并修复 | 短日期输入增加格式与长度保护。 |
| 17 | low | water-business/src/main/java/com/bixww/ss/service/impl/SsStationKServiceImpl.java:49-52 | 已确认并修复 | maxValue 比较改为空值安全。 |
| 18 | medium | water-business/src/main/java/com/bixww/weixin/service/impl/WxAccountServiceImpl.java:72-94 | 已确认并修复 | 微信运行时配置在事务提交后同步，替换与移除操作串行化。 |
| 19 | low | water-business/src/main/java/com/bixww/ss/service/impl/SysPortalConfigServiceImpl.java:71-74 | 已确认并修复 | 门户配置查询增加 sort 升序。 |
| 20 | high | water-business/src/main/java/com/bixww/business/abac/cache/PolicyCacheManager.java:58-75 | 已确认并修复 | ABAC 自动配置已补充 RedisMessageListenerContainer，并将 PolicyCacheManager 注册到消息容器；相关集成测试通过。 |
| 21 | high | water-business/src/main/java/com/bixww/ss/service/impl/SsRuleActServiceImpl.java:61-69 | 已确认并修复 | 树节点更新拒绝自身或后代作为新父节点。 |
| 22 | high | water-business/src/main/java/com/bixww/video/platform/controller/VideoPlatformController.java:181-203 | 已确认并修复 | 同步日志改用现有 ss_sys_operation_log，历史查询同步修正。 |
| 23 | medium | water-business/src/main/java/com/bixww/video/platform/controller/VideoPlatformController.java:155-188 | 已确认，需人工决策 | 视频同步仍按 platform_type 去重；可靠区分同类型平台实例需要 platform_id 字段及 schema/接口决策。 |
| 24 | medium | water-business/src/main/java/com/bixww/video/platform/controller/VideoPlatformController.java:206-220 | 已确认并修复 | 根机构改用 PostgreSQL ON CONFLICT (id) DO NOTHING 后重查。 |
| 25 | medium | water-business/src/main/java/com/bixww/ss/service/impl/SsHexinzhouislandInfoServiceImpl.java:91-115 | 已确认，需人工决策 | 河心洲导入仍有逐行查询与嵌套循环；需要保持现有导入去重语义并补充大文件基准后再优化。 |
| 26 | medium | water-business/src/main/java/com/bixww/weixin/service/impl/WxUserStationsServiceImpl.java:49-65 | 已确认，需人工决策 | 用户站点关联仍有先查后插并发窗口；项目未找到对应表结构，不能在不改 schema 的情况下可靠加唯一约束。 |
| 27 | medium | water-business/src/main/java/com/bixww/sl/service/impl/StRiverRServiceImpl.java:64-69 | 已确认并修复 | 最新水情缓存与 Mapper 统一使用 StRiverRDto。 |
| 28 | high | water-business/src/main/java/com/bixww/ss/service/impl/SsStcdFilesServiceImpl.java:82-90 | 已确认并修复 | 仅非空且不同的 filePath 才判定替换并删除旧文件。 |
| 29 | high | water-business/src/main/java/com/bixww/ss/model/SsMessageConfig.java:84-91 | 已确认并修复 | SsMessageConfig 增加无参构造器。 |
| 30 | medium | water-business/src/main/java/com/bixww/weixin/utils/MinioUtils.java:94-100 | 已确认并修复 | 多文件上传生成唯一对象名，避免覆盖。 |
| 31 | low | water-business/src/main/java/com/bixww/weixin/utils/MinioUtils.java:102-107 | 已确认并修复 | 文件名保留最后一个点后的完整复合扩展名。 |
| 32 | medium | water-business/src/main/java/com/bixww/weixin/model/WxFans.java:68-76 | 已确认并修复 | 不再从 nickname 推断关注状态。 |
| 33 | high | water-business/src/main/java/com/bixww/business/abac/interceptor/DataScopeInterceptor.java:159-177 | 已确认并修复 | 数据范围 SQL 改为词法扫描、括号深度与顶层查询识别；不支持结构失败关闭。 |
| 34 | medium | water-business/src/main/java/com/bixww/geosuite/dao/SsForecastGridsetDao.java:17-18 | 已确认，需人工决策 | SsForecastGridsetDao 的 @DataScope 与无 stcd 的目标模型不匹配；需要明确该查询的数据范围来源或模型/schema。 |
| 35 | high | common-auth-oauth/src/main/java/com/bixww/auth/oauth/endpoint/GetToken.java:37-41 | 已确认并修复 | 令牌请求改为 form-urlencoded，并使用标准 Base64 Basic 凭据。 |
| 36 | medium | common-auth-oauth/src/main/java/com/bixww/auth/oauth/config/OAuthRegisteredClientRepository.java:66-68 | 已确认并修复 | 授权码客户端显式 requireProofKey=false，保留既有非 PKCE 客户端。 |
| 37 | medium | water-business/src/main/java/com/bixww/sys/service/impl/SysRolesMenusServiceImpl.java:59-61 | 已确认并修复 | 恢复 SysRolesMenusService 单参数 insertList API。 |
| 38 | low | water-business/src/main/java/com/bixww/ss/mapper/SsMessageWechatMapper.java:20-24 | 已确认并修复 | 空 ID 列表删除返回 0。 |
| 39 | low | test-reports/ocr-final-preview.json:769-772 | 历史证据待更新 | 旧 ocr-final-preview 同时 added/deleted 的统计问题已被最终 preview 取代；最终覆盖核验为 713 唯一文件。 |
| 40 | high | common-auth-oauth/src/main/java/com/bixww/auth/oauth/support/sms/OAuth2ResourceOwnerSmsAuthenticationProvider.java:56-60 | 已确认，需人工决策 | SMS 登录 credentials 为 null，且当前流程缺少验证码校验；需要完整短信验证码设计，不能用占位密码掩盖。 |
| 41 | high | water-business/src/main/java/com/bixww/sys/controller/SysUserController.java:198-203 | 已确认并修复 | 批量删除增加固定 ID 1 与 admin 用户名保护。 |
| 42 | medium | test-reports/browser-route-audit.json:71-105 | 历史证据待更新 | 旧 browser-route-audit 对 /floods/dutyUser 的 hasError=false 与实际 404/渲染错误矛盾；保留原快照，不宣称该页通过。 |
| 43 | low | water-business/src/main/java/com/bixww/ss/mapper/SsMessageCallMapper.java:20-25 | 已确认并修复 | 空 ID 列表删除返回 0。 |
| 44 | high | water-business/src/main/java/com/bixww/business/abac/engine/DefaultPolicyEvaluator.java:126-132 | 已确认并修复 | 角色策略缓存刷新改为精确删除 abac:policy:<roleId>。 |
| 45 | high | water-business/src/main/java/com/bixww/meteo/controller/MeteoNcController.java:47-60 | 已确认，需人工决策 | MeteoNcController 缺少功能权限，现有菜单无对应权限码；需权限设计后再补，不能猜测授权码。 |
| 46 | medium | water-business/src/main/java/com/bixww/meteo/controller/MeteoNcController.java:114-123 | 已确认并修复 | NC 批量解析复用同一 rule，消除每文件重复查询。 |
| 47 | medium | water-business/src/main/java/com/bixww/meteo/controller/MeteoNcController.java:199-206 | 已确认并修复 | NC 解析日志写入失败记录 error 日志。 |
| 48 | high | water-business/src/main/java/com/bixww/ss/controller/SsMessageDingController.java:17-61 | 已确认，需人工决策 | SsMessageDingController 缺少功能权限，现有菜单无对应权限码。 |
| 49 | high | water-business/src/main/java/com/bixww/weixin/service/impl/MsgReplyServiceImpl.java:61-64 | 已确认并修复 | 自动回复执行前检查 switchover。 |
| 50 | medium | scripts/audit_endpoints.py:43-54 | 已确认并修复 | 修复无参数映射注解的解析。 |
| 51 | medium | scripts/audit_endpoints.py:80-82 | 已确认并修复 | 修复 @RequestParam defaultValue 的 required 语义。 |
| 52 | high | common-auth-oauth/src/main/java/com/bixww/auth/oauth/support/CustomeOAuth2AccessTokenGenerator.java:31-34 | 已确认并修复 | 注册客户端显式使用 REFERENCE access token format，与生成器匹配。 |
| 53 | high | water-business/src/main/java/com/bixww/ss/controller/SsDangerAreaInfoController.java:33-76 | 已确认，需人工决策 | SsDangerAreaInfoController 缺少功能权限，现有菜单无对应权限码。 |
| 54 | medium | water-business/src/main/java/com/bixww/ss/controller/SsDataReceptionExpController.java:24-28 | 部分修复，需人工决策 | 部分修复：SsDataReceptionExpMapper 已增加数据范围；控制器仍无功能权限码，需权限模型决策。 |
| 55 | high | water-business/src/main/java/com/bixww/ss/controller/SsMessageCallController.java:29-58 | 已确认，需人工决策 | SsMessageCallController 缺少功能权限，现有菜单无对应权限码。 |
| 56 | high | water-business/src/main/java/com/bixww/ss/controller/SsMessageHistoryController.java:25-29 | 已确认，需人工决策 | SsMessageHistoryController 缺少功能权限/数据范围，涉及手机号与消息内容，需权限模型决策。 |
| 57 | medium | test-reports/functional-action-smoke-results.json:58-76 | 历史证据待更新 | 旧 smoke 结果未验证“修改”确实更新既有记录，属于测试证据不足，不能据此宣称修改功能通过。 |
| 58 | high | water-business/src/main/java/com/bixww/video/org/controller/VideoOrgController.java:35-49 | 已确认并修复 | 视频组织树查询应用 ABAC 站点过滤。 |
| 59 | medium | water-business/src/main/java/com/bixww/video/org/controller/VideoOrgController.java:89-96 | 已确认并修复 | 组织树删除一次读取全表并在内存收集子树，消除 N+1。 |
| 60 | high | water-business/src/main/java/com/bixww/weixin/controller/WxAccountController.java:46-57 | 已确认，需人工决策 | WxAccountController 保存/删除缺少管理员或功能权限，需权限模型决策。 |
| 61 | high | water-business/src/main/java/com/bixww/weixin/controller/WxQrCodeController.java:41-81 | 已确认，需人工决策 | WxQrCodeController 缺少功能权限且以客户端 Cookie appid 作为租户边界，需服务端租户鉴权设计。 |
| 62 | high | water-business/src/main/resources/persistence/dao/com/bixww/ss/dao/SsStcdFilesDao.xml:5-9 | 已确认并修复 | 站点文件 JOIN 查询 @DataScope 指定 tableAlias="ss"。 |
| 63 | medium | water-business/src/main/java/com/bixww/ss/service/impl/SsMessageAudioServiceImpl.java:114-123 | 已确认并修复 | MQTT 改为 QoS 1，并使用 1.2.2 同步 publish 的完成语义。 |
| 64 | medium | water-business/src/main/java/com/bixww/ss/service/impl/SsMessageAudioServiceImpl.java:92-96 | 已确认并修复 | MQTT 命令 ts 改为当前时间戳。 |
| 65 | high | common-auth-oauth/src/main/java/com/bixww/auth/oauth/support/core/CustomeOAuth2TokenCustomizer.java:29-30 | 已确认并修复 | token claims 仅投影安全用户字段，不序列化完整 OauthUser。 |
| 66 | medium | common-auth-oauth/src/main/java/com/bixww/auth/oauth/support/base/OAuth2ResourceOwnerBaseAuthenticationProvider.java:213-215 | 已确认并修复 | 按 OAuth2AuthenticationException、AuthenticationException、其他异常分类处理。 |
| 67 | medium | water-business/src/main/java/com/bixww/ss/service/impl/SsDangerAreaInfoServiceImpl.java:127-134 | 已确认并修复 | 危险区更新先删除旧阈值再按当前 DTO 重建，空白阈值可清除。 |
| 68 | low | water-business/src/main/java/com/bixww/sys/service/impl/SysUserServiceImpl.java:260-267 | 已确认，需人工决策 | SysUser 批量删除返回用户行与关联行总数；需确认既有 API 返回语义后再改，避免破坏调用方。 |
| 69 | low | water-business/src/main/java/com/bixww/ss/service/impl/SsDangerAreaInfoServiceImpl.java:320-323 | 已确认并修复 | 导入 IOException 返回结构化 error/success/repeat 统计。 |

## 5. 需要人工决策的未决项

1. **服务间认证**：`@Inner` 不能继续仅凭 `from: Y` 放行，需要网关或机器凭据方案。
2. **功能权限**：Meteo NC、钉钉、危险区、智能语音、消息历史、微信账号和二维码等接口缺少权限码；需先确定菜单/角色授权设计。
3. **SMS 登录**：需完整验证码校验与认证凭据设计。
4. **数据模型**：视频平台去重需平台实例 ID；预报网格数据范围缺 stcd；用户站点关联缺表结构/唯一约束。
5. **API 语义**：SysUser 批量删除返回值需确认调用方契约。
6. **性能**：河心洲大文件导入需基准测试后优化，避免改变去重语义。

## 6. 回归与限制

- 首次全量测试因 forked JVM 本机内存不足崩溃；改用 `forkCount=0` 后完成编译并暴露 ABAC 缺少 `RedisMessageListenerContainer`。已补充自动注册，7 个定向集成测试通过，最终全量测试通过：`common-auth-basic` 4 个、`water-business` 67 个，共 71 个，0 failures、0 errors、0 skipped。日志：`test-reports/maven-test-full-2026-11-30-final.log`。
- 已停止占用 JAR 的本项目后端进程 PID 25084，最终 Spring Boot 可执行 JAR 重打包成功；清单包含 `JarLauncher`、`WaterBusinessApplication`、`BOOT-INF/classes` 与 `BOOT-INF/lib`，归档完整性检查通过。日志：`test-reports/maven-package-2026-11-30-final.log`。
- Basic 模块 4 个测试、定向 `DataScopeInterceptorTest` 6 个测试、`MergedModulesCompatibilityTest` 3 个测试全部通过。ABAC 测试覆盖外层 ORDER BY、窗口函数、CTE、UNION 和失败关闭，并发现且修复了过滤条件与后续 SQL 关键字之间缺少空格的问题。
- 最终 JAR 已重新启动，PID 15572，监听 15010；启动日志确认 `PolicyCacheManager` 注册及 `Started WaterBusinessApplication`。日志：`test-reports/backend-runtime-2026-11-30.log`。
- `maven.compiler.release=8` 要求使用 JDK 9+ 构建；JDK 8 本身不能解析 `--release`。本轮使用 JDK 17 构建并核验字节码为 Java 8。
- Python 不可用，`audit_database.py`、`audit_endpoints.py`、`build_audit_report.py` 未实际运行；旧接口清单、匿名访问快照和浏览器审计不得当作当前完整证据。
- 未提交、未推送。
