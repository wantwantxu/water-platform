# 后端业务动作能力清单（Controller × PostgreSQL demo）

- 调查时间：2026-11-27 18:23（UTC+8）；仓库：`D:\Work\Code\my\water-platform`。
- 只读扫描：`water-business/src/main/java/**/*Controller.java` 的 HTTP 注解，并补充条件启用的 `TokenEndpoint`；未新增接口、未修改代码或数据库。
- 数据库：`docker exec water-platform-postgres psql -U water -d water_demo`，仅执行 `information_schema`、`count(*)` 和用户/角色关联查询。
- 统计口径：159 个 `*Controller.java`，158 个存在方法级映射，共 719 个方法映射；`SsRuleTriggerController` 只有类级 `/ss/ruleTrigger`。分类：查询 276、新增 119、修改 103、删除 100、批量删除 42、导入 18、导出 16、其他写/计算 45。
- 表中 `ANY` 表示 `@RequestMapping` 未限定 HTTP 方法；`GET …` 等为真实映射。`saveOrUpdate` 归入修改（兼具新增语义）；上传文件统归导入，下载/导出文件统归导出。路径按类级与方法级注解拼接，不推断运行时可选路径变量。

## 1. 按业务域列出端点

### 1.1 认证与鉴权（auth）

| 动作 | 端点 |
|---|---|
| 新增 | — |
| 修改 | — |
| 删除 | — |
| 批量删除 | — |
| 导入 | — |
| 导出 | — |
| 查询 | `GET /auth/test/echo`；`GET /auth/test/perm`；`GET /auth/test/debug` |
| 其他写 | `POST /auth/login`；`POST /auth/logout`；条件启用 OAuth 时另有 `GET /token/login`、`GET /token/confirm_access`、`GET /token/check_token`、`DELETE /token/logout`、`DELETE /token/{token}`（当前 `authorization-server.enabled=false`） |

### 1.2 系统与权限（sys）

| 动作 | 端点 |
|---|---|
| 新增 | `POST /sysDataPolicy/save`；`POST /sysDept/save`；`ANY /sysDict/save`；`ANY /sysLog/save`；`POST /sysMenu/save`；`POST /sysOauthClientDetails/save`；`POST /sysOffice/save`；`POST /sysRole/save`；`POST /sysRolesBaseLayers/saveBatch`；`POST /sysRolesClients/save`；`POST /sysRolesDepts/saveBatch`；`POST /sysRolesLayers/saveBatch`；`ANY /sysRolesMenus/save`；`ANY /sysRolesMenus/saveList`；`POST /sysRolesStations/save`；`POST /sysRolesSystems/saveBatch`；`POST /sysSystem/save`；`POST /sysUser/save`；`ANY /sysUsersDepts/save`；`POST /sysUsersRoles/save`；`POST /sysUsersRoles/saveBatch`；`POST /sysUsersStations/save` |
| 修改 | `POST /sysDataPolicy/update`；`ANY /sysDept/update`；`ANY /sysDict/update`；`ANY /sysLog/update`；`POST /sysMenu/update`；`POST /sysOauthClientDetails/update`；`ANY /sysOffice/update`；`ANY /sysRole/update`；`POST /sysRolesStations/updateById`；`ANY /sysSystem/update`；`ANY /sysUser/updateById`；`POST /sysUsersStations/updateById` |
| 删除 | `POST /sysDataPolicy/delete`；`ANY /sysDept/delete`；`ANY /sysDict/delete`；`ANY /sysLog/delete`；`POST /sysMenu/delete`；`POST /sysOauthClientDetails/delete`；`ANY /sysOffice/delete`；`ANY /sysRole/delete`；`POST /sysRolesClients/delete`；`ANY /sysRolesMenus/delete/{roleId}`；`POST /sysRolesStations/delete`；`POST /sysSystem/delete`；`POST /sysUser/delete`；`ANY /sysUsersDepts/delete`；`POST /sysUsersStations/delete` |
| 批量删除 | `POST /sysDept/deleteMultiple`；`POST /sysDict/deleteMultiple`；`POST /sysMenu/deleteMultiple`；`POST /sysOauthClientDetails/deleteMultiple`；`POST /sysOffice/deleteMultiple`；`POST /sysRole/deleteMultiple`；`POST /sysRolesClients/deleteMultiple`；`POST /sysRolesStations/deleteMultiple`；`POST /sysSystem/deleteMultiple`；`POST /sysUser/deleteMultiple`；`POST /sysUsersStations/deleteMultiple`；按角色清空授权：`POST /sysRolesBaseLayers/deleteByRole`、`POST /sysRolesDepts/deleteByRole`、`POST /sysRolesLayers/deleteByRole`、`POST /sysRolesSystems/deleteByRole` |
| 导入 | `POST /sysUser/importExcel`；`POST /sysOffice/importExcel` |
| 导出 | `POST /sysOffice/exportExcel` |
| 查询 | `GET /sysDataPolicy/list`；`GET /sysDataPolicy/{id}`；`GET /sysDataPolicy/listByRole/{roleId}`；`GET /sysDataPolicy/preview`；`GET /sysDataPolicy/previewByRole/{roleId}`；`GET /sysDept/tree`；`GET /sysDept/list`；`GET /sysDict/listDict`；`GET /sysDict/list`；`GET /sysLog/list`；`GET /sysMenu/list`；`GET /sysMenu/treeList`；`GET /sysOauthClientDetails/list`；`GET /sysOauthClientDetails/{clientId}`；`GET /sysOffice/list`；`GET /sysPortal/init`；`GET /sysRole/list`；`GET /sysRolesBaseLayers/listByRole/{roleId}`；`GET /sysRolesClients/list`；`GET /sysRolesDepts/listByRole/{roleId}`；`GET /sysRolesLayers/listByRole/{roleId}`；`GET /sysRolesMenus/list`；`GET /sysRolesStations/list`；`GET /sysRolesSystems/listByRole/{roleId}`；`GET /sysSystem/list`；`GET /sysSystem/listAll`；`GET /sysUser/ssoLogin`；`GET /sysUser/list`；`GET /sysUser/info`；`GET /sysUser/info/{username}`；`GET /sysUser/listResource`；`GET /sysUser/getList`；`GET /sysUser/code/getCode`；`GET /sysUser/code/verifyCode`；`GET /sysUsersDepts/list/{userId}`；`GET /sysUsersDepts/listUsersByDeptId/{deptId}`；`GET /sysUsersRoles/list/{userId}`；`GET /sysUsersStations/list` |
| 其他写 | `POST /sysUser/logout`；`POST /sysUser/clearField` |

### 1.3 基础水文与曲线（sl）

| 动作 | 端点 |
|---|---|
| 新增 | `POST /stdayev/save`；`POST /stestat/save`；`POST /sl/stPptnR/insertBatch`；`POST /sl/stPptnR`；`ANY /stPstatR/save`；`ANY /sl/stRvfcchB/save`；`POST stsoilch/save`；`POST /sl/stStbprpB`；`POST /sl/stStbprpB/saveBatch`；`POST /sl/stZqrlB/save`；`ANY /sl/stZvarlB/save` |
| 修改 | `POST /stdayev/update`；`POST /stestat/update`；`PUT /sl/stPptnR`；`ANY /stPstatR/update`；`POST /sl/stRiverR/batch`（saveOrUpdateBatch）；`ANY /sl/stRvfcchB/update/{id}`；`POST stsoilch/update`；`PUT /sl/stStbprpB` |
| 删除 | `POST /stdayev/delete`；`POST /stestat/delete`；`DELETE /sl/stPptnR`；`ANY /stPstatR/delete`；`ANY /sl/stRvfcchB/delete/{id}`；`POST stsoilch/delete`；`DELETE /sl/stStbprpB/{stcd}`；`POST /sl/stZqrlB/delete`；`POST /sl/stZqrlB/deleteCurve`；`ANY /sl/stZvarlB/delete`；`ANY /sl/stZvarlB/deleteCurve` |
| 批量删除 | `POST /stdayev/deleteMultiple`；`POST /stestat/deleteMultiple`；`POST stsoilch/deleteMultiple`；`DELETE /sl/stStbprpB/deleteMultiple`；`POST /sl/stZqrlB/deleteMultiple`；`ANY /sl/stZvarlB/deleteMultiple` |
| 导入 | `POST /stdayev/importExcel`；`POST /stestat/importExcel`；`POST stsoilch/importExcel`；`POST /sl/stZqrlB/import`；`ANY /sl/stZvarlB/import` |
| 导出 | `POST /stdayev/exportData`；`POST /stestat/exportData`；`POST stsoilch/exportData`；`GET /sl/stZqrlB/export`；`GET /sl/stZvarlB/export` |
| 查询 | `GET /stdayev/list`；`GET /stestat/list`；`GET /sl/stPptnR/listHistoricalData`；`GET /sl/stPptnR/list`；`GET /sl/stPptnR/listLatestInstantRain`；`GET /sl/stPptnR/listRainStation`；`GET /sl/stPptnR/getLatestRain`；`GET /sl/stPptnR/listTopRainStation`；`GET /sl/stPptnR/listTopBeyondStation`；`GET /sl/stPptnR/countExceedingThreshold`；`GET /sl/stPptnR/listRainRecords`；`GET /sl/stPptnR/countRainRecords`；`GET /sl/stPptnR/listDailyRainByDateRange`；`ANY /stPstatR/list`；`GET /sl/stRiverR/listHistoricalData`；`GET /sl/stRiverR/listLatestWaterByStation`；`GET /sl/stRsvrR/listHistoricalData`；`GET /sl/stRsvrR/list`；`GET /sl/stRsvrR/listLatestWaterByStation`；`GET /sl/stRsvrR/listNew`；`ANY /sl/stRsvrfcchB/list`；`ANY /sl/stRsvrfcchB/listType`；`ANY /sl/stRsvrfsrB/list`；`ANY /sl/stRvfcchB/get`；`ANY /sl/stRvfcchB/list`；`ANY /sl/stSoilR/listNew`；`ANY /sl/stSoilR/list`；`GET stsoilch/list`；`GET /sl/stStbprpB/get`；`GET /sl/stStbprpB/list`；`GET /sl/stStbprpB/search`；`GET /sl/stStbprpB/listAll`；`GET /sl/stZqrlB/list`；`GET /sl/stZqrlB/stations`；`ANY /sl/stZvarlB/list`；`ANY /sl/stZvarlB/getW`；`GET /sl/stZvarlB/stations`；`GET /sl/water/listLatest` |
| 其他写 | — |

### 1.4 统计与 station 状态（stats）

| 动作 | 端点 |
|---|---|
| 新增/修改/删除/批量删除/导入/导出 | — |
| 查询 | `GET /stats/rainfall/getTotalRain`；`GET /stats/rainfall/listCumulativeRainByStation`；`GET /stats/rainfall/getDailyRain`；`GET /stats/rainfall/getHourlyCumulative`；`GET /stats/rainfall/getHourlySumByIntervals`；`GET /stats/rainfall/getTopRainStations`；`GET /stats/rainfall/getRainByIntervals`；`GET /stats/rainfall/listAreaRainfall`；`GET /stats/river/listExceedWarning`；`GET /stats/river/listExceedGuarantee`；`GET /stats/river/minZ`；`GET /stats/river/maxZ`；`GET /stats/rsvr/listExceedFloodLimit`；`GET /stats/rsvr/listExceedCheckLevel`；`GET /stats/rsvr/listExceedAnyLimit`；`GET /stats/rsvr/getLatestTotalStorage`；`GET /stats/water/day/getFullWaterLevelTable`；`GET /stats/water/day/getFullFlowTable`；`GET /stats/water/day/getWaterLevelTable`；`ANY /stats/stationCounter/list` |
| 其他写 | `POST /stats/water/day/backfillOneYear` |

### 1.5 预报模型与计算（forecast）

| 动作 | 端点 |
|---|---|
| 新增 | `POST /fcst/pr`；`POST /fcst/peakLagTime`；`POST /fcst/unitHydrograph`；`POST /fcst/reachRel/save`；`POST /fcst/reachRel/batchSave`；`POST /fcst/model/params/save`；`POST /fcst/objects/save`；`POST /fcst/plan/save`；`POST /fcst/plan/saveAndRelStation`；`POST /fcst/planParams/save`；`POST /ss/pa/partition/insert`；`POST /ss/pa/plan/insert`；`POST /ss/pa/planParams/insert`；`POST /ss/pa/value/add` |
| 修改 | `PUT /fcst/pr`；`PUT /fcst/peakLagTime`；`PUT /fcst/unitHydrograph`；`POST /fcst/paramsCalibrationConfig/saveOrUpdate`；`POST /fcst/pointParam/update`；`POST /fcst/model/params/update`；`POST /fcst/plan/updateRelModelAndStation`；`POST /fcst/planParams/update`；`POST /ss/pa/partition/updateById`；`POST /ss/pa/plan/updateById`；`POST /ss/pa/planParams/updateById`；`POST /ss/pa/stationParams/updateById`；`PUT /ss/pa/value/update`；`POST /fcst/updown/saveOrUpdateRelation`；`POST /fcst/updown/saveRelation`；`POST /fcst/updown/calibrate` |
| 删除 | `DELETE /fcst/pr`；`DELETE /fcst/peakLagTime`；`DELETE /fcst/unitHydrograph`；`DELETE /fcst/paramsCalibrationConfig/delete/{id}`；`POST /fcst/reachRel/remove/{id}`；`POST /fcst/model/params/remove/{id}`；`POST /fcst/objects/remove/{id}`；`POST /fcst/plan/remove/{id}`；`POST /fcst/planParams/remove/{id}`；`POST /ss/pa/partition/delete`；`POST /ss/pa/plan/delete`；`POST /ss/pa/planParams/delete`；`DELETE /ss/pa/value/byId/{id}` |
| 批量删除 | — |
| 导入 | `POST /fcst/pr/import`；`POST /fcst/peakLagTime/import`；`POST /fcst/unitHydrograph/import` |
| 导出 | `GET /fcst/pr/export`；`GET /fcst/peakLagTime/export`；`GET /fcst/unitHydrograph/export` |
| 查询 | `GET /fcst/pr/list`；`GET /fcst/pr/getMatrix`；`GET /fcst/pr/{id}`；`GET /fcst/peakLagTime/list`；`GET /fcst/peakLagTime/{id}`；`GET /fcst/unitHydrograph/list`；`GET /fcst/unitHydrograph/{id}`；`GET /fcst/paramsCalibrationConfig/list`；`GET /fcst/paramsCalibrationDetail/list`；`GET /fcst/cascade/getResult`；`GET /fcst/reachRel/list`；`GET /fcst/reachRel/listByRoot`；`POST /fcst/pointParam/getResult`；`GET /fcst/riverNet/list`；`GET /fcst/model/list`；`GET /fcst/model/params/list`；`GET /fcst/objects/boundary/list`；`GET /fcst/objects/list`；`GET /fcst/plan/listByModelId`；`GET /fcst/plan/list`；`GET /fcst/planParams/list`；`GET /fcst/planRelStation/list`；`GET /fcst/planRelStation/listRelStcd`；`GET /fcst/planRelStation/getAutoRel`；`GET /fcst/planResults/list`；`GET /ss/pa/partition/list`；`GET /ss/pa/plan/list`；`GET /ss/pa/planParams/list`；`POST /ss/pa/planResult/list`；`GET /ss/pa/value/byId/{id}`；`POST /ss/pa/value/list`；`POST /ss/pa/value/listPage`；`GET /fcst/stationData/status`；`GET /fcst/updown/getByDownStcd`；`GET /fcst/updown/listResult` |
| 其他写 | `POST /fcst/paramsCalibrationConfig/run`；`POST /fcst/paramsCalibrationConfig/autoTune`；`POST /fcst/cascade/run`；`POST /fcst/floodRouting/engine/route`；`POST /fcst/muskingum/run`；`POST /fcst/updown/run`；`POST /fcst/xaj/run`；异常写法：`GET /fcst/planRelStation/save`、`GET /fcst/planRelStation/saveAutoRel`（GET 执行写入） |

### 1.6 值班、预警与阈值（duty + threshold）

| 动作 | 端点 |
|---|---|
| 新增 | 阈值公共：`POST /ss/duty/config/{basinThreshold,colorThreshold,dryThreshold,gateStationConditionThreshold,gateWaterLevelThreshold,missing,overThreshold,rainThreshold,riseThreshold,voltageThreshold}/save`；多数另有 `/saveBatch`（`basinThreshold` 无）；电站阈值：`POST /ss/duty/config/powerStationThreshold/{flowUp,flowDown,waterOver,flowOver}/save` 及 `/saveBatch`；`POST /ss/duty/externalTransferConfig/save` |
| 修改 | 上述 10 个普通阈值域的 `/update`、`/updateStatus`；电站四类阈值的 `/update`、`/updateStatus`；`POST /ss/duty/externalTransferConfig/saveOrUpdate`；`GET /ss/duty/warn/log/updateHandleStatus` |
| 删除 | 上述 10 个普通阈值域的 `GET …/delete`；电站四类阈值的 `GET …/delete`；`GET /ss/duty/externalTransferConfig/delete` |
| 批量删除 | — |
| 导入/导出 | — |
| 查询 | `GET /ss/duty/externalTransferLog/list`；`GET /ss/duty/telemetryMessage/getLatestMessage`；`GET /ss/duty/telemetryStation/search`；`POST /ss/duty/warn/log/listPage`；`GET /ss/duty/warn/log/listCountByWarnType`；`GET /ss/duty/warn/log/listWarnCountByTypeAndStation`；`GET /ss/duty/warn/log/sseWarnCountByTypeAndStation`；`GET /ss/duty/warn/log/sseRecentWarnLogs`；`GET /ss/duty/warn/log/listStationsWithWarnTypes`；普通阈值 `GET …/{id}`（`colorThreshold`、`dryThreshold`、`overThreshold` 无）及 `GET …/list`；电站 `GET /ss/duty/config/powerStationThreshold/{id}` 与四类 `…/list`；`GET /ss/duty/externalTransferConfig/list` |
| 其他写 | `POST /ss/duty/warn/notify/send`；`POST /ss/duty/warn/notify/manualVoice` |

### 1.7 通知与值班排班（notify）

| 动作 | 端点 |
|---|---|
| 新增 | `POST /ss/notify/channelAccount/save`；`POST /ss/notify/rule/save`；`ANY /ss/notify/dutySchedule/save`；`ANY /ss/notify/personnelInfo/save`；`ANY /ss/notify/relPersonnelTag/save`；`ANY /ss/notify/tag/save` |
| 修改 | `POST /ss/notify/channelAccount/update`；`POST /ss/notify/channelAccount/updateStatus`；`POST /ss/notify/rule/update`；`ANY /ss/notify/dutySchedule/update`；`ANY /ss/notify/personnelInfo/update`；`ANY /ss/notify/relPersonnelTag/update`；`ANY /ss/notify/tag/update` |
| 删除 | `GET /ss/notify/channelAccount/delete`；`GET /ss/notify/rule/delete`；`ANY /ss/notify/dutySchedule/delete`；`ANY /ss/notify/personnelInfo/delete`；`ANY /ss/notify/relPersonnelTag/delete`；`ANY /ss/notify/tag/delete` |
| 批量删除/导出 | — |
| 导入 | `POST /ss/notify/dutySchedule/importDutySchedule` |
| 查询 | `GET /ss/notify/channelAccount/list`；`GET /ss/notify/rule/listEnable`；`GET /ss/notify/rule/listRelRoute`；`GET /ss/notify/rule/{id}`；`ANY /ss/notify/dutySchedule/listDutyPersonnel`；`ANY /ss/notify/dutySchedule/list`；`ANY /ss/notify/personnelInfo/list`；`ANY /ss/notify/relPersonnelTag/list`；`ANY /ss/notify/relPersonnelTag/treeList`；`ANY /ss/notify/tag/list`；`POST /ss/notify/sendLog/listPage` |
| 导出 | `GET /ss/notify/dutySchedule/exportDutySchedule` |
| 其他写 | `POST /ss/notify/v1/sendByRule`；`GET /ss/notify/v1/escalation/cancelPending`；`GET /ss/notify/v1/escalation/cancelByWarnLog`；`POST /ss/notify/sendLog/cancelPending`；`POST /ss/notify/dutySchedule/adjust`；`POST /ss/notify/channelAccount/test`；`ANY /ss/notify/dingding/send`；`ANY /ss/notify/wechatWork/send`；`POST /ss/notify/sms/sendCode`；`POST /aliyun/voice/callback` |

### 1.8 视频与设备（video）

| 动作 | 端点 |
|---|---|
| 新增 | `POST /video/org/save`；`POST /video/platform/save`；`POST /ss/video/hierarchy/insert` |
| 修改 | `ANY /ss/video/update`；`PUT /ss/video/hierarchy/update` |
| 删除 | `POST /video/org/delete`；`POST /video/platform/delete`；`ANY /ss/video/delStation`；`DELETE /ss/video/hierarchy/deleteById` |
| 批量删除/导入/导出 | — |
| 查询 | `ANY /hik/cameras/preview/getUrl`；`GET /hik/cameras/preview/getTalkUrl`；`GET /hik/cameras/preview/getPic`；`GET /hik/cameras/preview/getUrlByStcd`；`GET /hik/cameras/preview/getUrlAddress`；`GET /hik/cameras/preview/getV1Url`；`ANY /hik/regions/root`；`GET /hik/regions/listSubResources`；`GET /hik/regions/listRegionIndexCode`；`GET /hik/regions/listRegionIndexCodeV1`；`ANY /hik/resource/listPage`；`GET /hik/resource/listCameras`；`GET /video/org/tree`；`GET /video/platform/list`；`GET /video/platform/syncLogs`；`ANY /sn/video/listByStcd`；`ANY /ss/videoConfig/getVideoUrl`；`ANY /ss/video/list`；`ANY /ss/video/listWithStation`；`GET /ss/video/hierarchy/listVideoTree`；`GET /tn/video/getToken`；`ANY /ys/config/getToken`；`ANY /ys/config/getSelfToken`；`ANY /ys/videoDevice/listByStcd`；`ANY /ys/videoDevice/list`；`ANY /ys/videoDevice/listByRvnm` |
| 其他写 | `POST /hik/event/receiveData`；`ANY /hik/init/initCameras`；`POST /hik/init/syncHierarchyWithCameras`；`POST /hik/regions/syncHierarchyWithCameras`；`POST /video/platform/connect`；`POST /video/platform/sync` |

### 1.9 空间分析与网格（geosuite）

| 动作 | 端点 |
|---|---|
| 新增/修改/删除/批量删除/导入/导出 | — |
| 查询 | `POST /contour/listFeatureXyRain`；`POST /contour/listFeatureXyRainMinute`；`ANY /contour/get`；`ANY /contour/getLastModified`；`ANY /contour/getMinute`；`ANY /contour/getHourPng`；`ANY /contour/getSumHourPng`；`ANY /contour/getSumDay` |
| 其他写/计算 | `ANY /contour/idw`；`ANY /contour/kriging`；`ANY /contour/test`；`ANY /contour/genPng` |

### 1.10 气象数据（meteo）

| 动作 | 端点 |
|---|---|
| 新增 | `POST /meteo/api/save`；`POST /meteo/nc/rule` |
| 修改/批量删除/导入/导出 | — |
| 删除 | `POST /meteo/api/delete` |
| 查询 | `GET /meteo/api/list`；`GET /meteo/nc/rule`；`GET /meteo/nc/logs` |
| 其他写 | `POST /meteo/api/toggle`；`POST /meteo/api/test`；`POST /meteo/nc/parse`；`POST /meteo/nc/scan` |

### 1.11 物联网（iot）

| 动作 | 端点 |
|---|---|
| 新增 | `POST /ss/iotThingModel/save`；`POST /ss/iotThingModel/saveDetail` |
| 修改 | `POST /ss/iotThingModel/update` |
| 删除 | `POST /ss/iotThingModel/delete` |
| 批量删除 | `POST /ss/iotThingModel/deleteMultiple` |
| 导入/导出 | — |
| 查询 | `GET /ss/iotThingModel/list`；`GET /ss/iotThingModel/listAll`；`GET /ss/iotThingModel/detail` |
| 其他写 | — |

### 1.12 微信与 CMS（weixin + cms）

| 动作 | 端点 |
|---|---|
| 新增 | `POST /wxadmin/article/save`；`POST /wxadmin/account/save`；`POST /wxadmin/qrCode/createTicket`；`POST /wxadmin/userStations/save`；`POST /wxadmin/userStations/approve`；`POST /wxadmin/userStations/batchApprove` |
| 修改 | `POST /wxadmin/article/update`；`POST /wxadmin/menu/updateMenu` |
| 删除 | `POST /wxadmin/article/delete`；`POST /wxadmin/account/delete`；`POST /wxadmin/msg/delete`；`POST /wxadmin/qrCode/delete`；`POST /wxadmin/userStations/delete` |
| 批量删除/导出 | — |
| 导入 | `POST /wxadmin/articleFiles/upload` |
| 查询 | `GET /wxadmin/article/list`；`GET /wxadmin/article/get`；`POST /wxadmin/article/queryArticleData`；`ANY /wxadmin/articleFiles/get`；`GET /wxadmin/category/listAll`；`GET /wxadmin/account/list`；`GET /wxadmin/account/info/{appid}`；`ANY /wx/config/menu`；`GET /wxadmin/menu/getMenu`；`GET /wxadmin/msg/list`；`GET /wxadmin/msg/info/{id}`；`GET /wxadmin/qrCode/list`；`GET /wxadmin/qrCode/info/{id}`；`GET /wxadmin/userStations/list`；`GET /wxadmin/userStations/listAvailable` |
| 其他写 | `POST /wxadmin/msg/reply` |

### 1.13 综合业务、AI、消息与灾害（ss）

| 动作 | 端点 |
|---|---|
| 新增 | `POST /ss/ai/agentWorkflow/save`；`POST /ss/ai/knowledgeBase/save`；`POST /ss/ai/ragStrategy/save`；`POST /ss/basin/insert`；`POST /ss/basinRainStationWeight/insert`；`POST /ss/config/mapBaseLayer/save`；`POST /ss/config/mapLayer/save`；`POST /SsDangerAreaInfo/save`；`ANY /ssdutyuser/insert`；`ANY /emergencyplan/insert`；`POST /ssHexinzhouislandInfo/save`；消息配置类 `POST /ss/message{Audio,Call,Config,Ding,Mail,Person,Tag,Wechat}/save`；`POST /ss/messageConfig/saveAll`；`POST /ss/ruleAct/save`；`POST /ssSparePartsInfo/insert`；`POST /ss/stcd/damage/insert`；`POST /ss/stcdFiles/insert`；`POST /ss/portalConfig/save` |
| 修改 | `POST /ss/ai/agentWorkflow/update`；`POST /ss/ai/knowledgeBase/update`；`POST /ss/ai/ragStrategy/update`；`POST /ss/basin/update`；`POST /ss/basinRainStationWeight/update`；`POST /ss/config/mapBaseLayer/update`；`POST /ss/config/mapLayer/update`；`POST /SsDangerAreaInfo/updateById`；`ANY /ssdutyuser/updateById`；`ANY /emergencyplan/updateById`；`POST /ssHexinzhouislandInfo/update`；消息配置类 `POST /ss/message{Audio,Call,Config,Ding,Mail,Person,Tag,Wechat}/update`；`POST /ss/reservoir/update`；`POST /ss/ruleAct/update`；`POST /ssSparePartsInfo/update`；`POST /ss/stcd/damage/update`；`POST /ss/stcdFiles/update`；`POST /ss/portalConfig/update` |
| 删除 | `POST /ss/ai/agentWorkflow/delete`；`POST /ss/ai/knowledgeBase/delete`；`POST /ss/ai/ragStrategy/delete`；`POST /ss/basin/delete`；`POST /ss/basinRainStationWeight/delete`；`POST /ss/config/mapBaseLayer/delete`；`POST /ss/config/mapLayer/delete`；`POST /SsDangerAreaInfo/delete`；`POST /ssdutyuser/delete`；`POST /emergencyplan/delete`；`POST /ssHexinzhouislandInfo/delete`；消息配置类 `POST /ss/message{Audio,Call,Config,Ding,Mail,Person,Tag,Wechat}/delete`；`POST /ss/reservoir/delete`；`POST /ss/ruleAct/delete`；`POST /ssSparePartsInfo/delete`；`POST /ss/stcd/damage/delete`；`POST /ss/stcdFiles/delete`；`POST /ss/portalConfig/delete` |
| 批量删除 | `POST /ss/ai/{agentWorkflow,knowledgeBase,ragStrategy}/deleteMultiple`；`POST /ss/basin/deleteMultiple`；`POST /ss/basinRainStationWeight/deleteMultiple`；`POST /ss/config/{mapBaseLayer,mapLayer}/deleteMultiple`；`POST /SsDangerAreaInfo/deleteMultiple`；`ANY /ssdutyuser/deleteMultiple`；`ANY /emergencyplan/deleteMultiple`；`POST /ssHexinzhouislandInfo/deleteMultiple`；`POST /ss/message{Audio,Call,Config,Ding,Mail,Person,Wechat}/deleteMultiple`；`POST /ss/reservoir/deleteMultiple`；`POST /ss/ruleAct/deleteMultiple`；`POST /ssSparePartsInfo/deleteMultiple`；`POST /ss/stcd/damage/deleteMultiple`；`POST /ss/stcdFiles/deleteMultiple`；`POST /ss/portalConfig/deleteMultiple` |
| 导入 | `POST /SsDangerAreaInfo/importData`；`POST /emergencyplan/upload`；`ANY /gridset/upload`；`POST /ssHexinzhouislandInfo/importExcel`；`POST /ssSparePartsInfo/importData`；`POST /ss/stcdFiles/upload` |
| 导出 | `ANY /SsDangerAreaInfo/exportData`；`POST /ssdutyuser/exportData`；`POST /emergencyplan/download`；`POST /ssHexinzhouislandInfo/exportData`；`POST /ss/reservoir/exportData`；`POST /ssSparePartsInfo/exportData` |
| 查询 | `GET /ss/ai/{agentWorkflow,knowledgeBase,ragStrategy}/list`；`GET /ss/basin/list`；`GET /ss/basin/search`；`GET /ss/basin/detail`；`GET /ss/basinRainStationWeight/list`；`GET /ss/basinRainStationWeight/detail`；`GET /ss/config/mapBaseLayer/list`；`GET /ss/config/mapBaseLayer/listBySysId`；`GET /ss/config/mapLayer/list`；`GET /ss/config/mapLayer/listBySysId`；`GET /SsDangerAreaInfo/list`；`GET /ssDataReceptionExp/list`；`ANY /ssdutyuser/list`；`ANY /emergencyplan/list`；`ANY /emergencyplan/showPdf`；`ANY /gridset/getNewTm`；`ANY /gridset/list`；`ANY /gridset/listLon`；`ANY /gridset/listSum`；`GET /ssHexinzhouislandInfo/list`；`ANY /ss/huananLog/list`；消息配置类 `GET /ss/message{Audio,Call,Config,Ding,History,Mail,Person,Tag,Wechat}/list`；`POST /ss/messageConfig/selectNameList`；`ANY /ss/region/list`；`GET /ss/reservoir/getOne`；`GET /ss/ruleAct/list`；`GET /ss/ruleAct/listStnm`；`GET /ssSparePartsInfo/list`；`ANY /ss/stcd/damage/list`；`GET /ss/stcdFiles/list`；`GET /ss/portalConfig/list`；`GET /ss/portalConfig/getBySystem` |
| 其他写 | `POST /ss/ai/agentWorkflow/toggleStatus/{id}`；`POST /ss/ai/agentWorkflow/run/{id}`；`POST /ss/ai/knowledgeBase/triggerBuild/{id}`；`POST /ss/ai/ragStrategy/test`；`POST /ss/basin/calcAreaRainfall`；`POST /ss/messagePerson/batchTagging`；`POST /ss/messagePerson/batchUnTagging` |

## 2. 当前 PostgreSQL 业务表与行数

以下为 `public` schema 全部 16 张业务表；行数为调查时 `count(*)` 快照，小表为精确值。

| 表 | 大致行数 | 说明 |
|---|---:|---|
| `ss_sys_user` | 3 | admin/operator/viewer |
| `ss_sys_dept` | 1 | 演示部门 |
| `ss_sys_users_depts` | 3 | 用户部门关联 |
| `ss_sys_role` | 3 | 三种角色 |
| `ss_sys_users_roles` | 3 | 用户角色关联 |
| `ss_sys_system` | 1 | 演示系统 |
| `ss_sys_menu` | 82 | 已初始化菜单 |
| `ss_sys_roles_menus` | 90 | 角色菜单授权 |
| `ss_sys_data_policy` | 2 | operator/viewer 的 ABAC 策略 |
| `ss_sys_operation_log` | 0 | 操作/认证审计表 |
| `st_stbprp_b` | 2 | 测站基本属性 |
| `st_river_r` | 0 | 河道水情，有表无数据 |
| `st_zqrl_b` | 2 | 水位流量关系曲线 |
| `st_zvarl_b` | 2 | 库容关系曲线 |
| `ss_video_org` | 3 | 视频组织/设备 |
| `ss_video_platform` | 1 | 视频平台配置 |

## 3. 已有 Controller 但 demo SQL 缺表的高风险项

判定：Controller/Service/Mapper 或 `@TableName` 已引用，但 `postgres_demo_init.sql` 未建表且当前库不存在。静态扫描发现 108 个显式 `@TableName` 表缺失；另有无注解、按类名默认映射或 XML 直接引用的表。以下按菜单暴露面和核心链路列高风险项。

| 优先级 | 业务域/菜单 | 高风险端点或链路 | 缺失表（示例） |
|---|---|---|---|
| P0 | 实时雨情、降雨统计、测站状态 | `/sl/stPptnR/**`、`/stats/rainfall/**`、`/fcst/stationData/status` | `st_pptn_r` |
| P0 | 水库水情、水库统计 | `/sl/stRsvrR/**`、`/stats/rsvr/**` | `st_rsvr_r` |
| P0 | 土壤墒情 | `/sl/stSoilR/**` | `st_soil_r` |
| P0 | 日蒸发量/蒸发量统计 | `/stdayev/**`、`/stestat/**` | `st_dayev_r`、`st_estat_r` |
| P0 | 防洪指标与基础数据 | `/sl/stRvfcchB/**`、`/sl/stRsvrfcchB/**`、`/sl/stRsvrfsrB/**`、`stsoilch/**` | `st_rvfcch_b`、`st_rsvrfcch_b`、`st_rsvrfsr_b`、`st_soilch_b` |
| P0 | 测站档案、水库扩展、备品备件、河心洲岛 | `/ss/stcdFiles/**`、`/ss/reservoir/**`、`/ssSparePartsInfo/**`、`/ssHexinzhouislandInfo/**` | `ss_stcd_files`、`ss_reservoir`、`ss_spareparts_info`、`ss_hexinzhouisland_info` |
| P0 | 视频设备管理 | `/ys/videoDevice/**`；SS 视频链路 `/ss/video/**`、`/ss/video/hierarchy/**` | `bixww_video_device`、`bixww_video_device_stcd`、`ss_video`、`ss_video_stcd`、`ss_video_hierarchy` |
| P0 | 物联网物模型/站点/报文 | `/ss/iotThingModel/**`、`/ss/duty/telemetryStation/**`、`/ss/duty/telemetryMessage/**` | `ss_iot_thing_model`、`ss_iot_thing_property`、`ss_iot_thing_event`、`ss_iot_thing_service_def`、`ss_telemetry_station`、`ss_telemetry_message` |
| P0 | 预警与通知 | `/ss/duty/warn/**`、`/ss/notify/**` | `ss_warn_log`、`ss_config_warn`、`ss_config_notify_rule`、`ss_rel_notifyrule_route`、`ss_config_channel_account`、`ss_personnel_info`、`ss_tag`、`ss_rel_personnel_tag`、`ss_duty_schedule`、`ss_notify_send_log` |
| P1 | 预报参数与对象 | `/fcst/pr/**`、`/fcst/peakLagTime/**`、`/fcst/unitHydrograph/**`、`/fcst/model/**`、`/fcst/plan/**`、`/ss/pa/**` | `ss_fcst_p_r`、`ss_fcst_peak_lag_time`、`ss_fcst_unit_hydrograph`、`ss_fcst_model*`、`ss_fcst_plan*`、`ss_fcst_objects*`、`ss_pa_*` |
| P1 | AI 知识与 Agent | `/ss/ai/**` | `ss_ai_agent_workflow`、`ss_ai_knowledge_base`、`ss_ai_rag_strategy` |
| P1 | 公众号/文章/注册用户 | `/wxadmin/**`、`/wx/config/menu` | `ss_wx_*`、`ss_category`、`ss_article`、`ss_article_files`、`ss_users_stations` |
| P1 | 系统字典、应用权限、机构、测站授权、门户/地图 | `/sysDict/**`、`/sysOffice/**`、`/sysOauthClientDetails/**`、`/sysRoles*/*`、`/sysUsersStations/**`、`/ss/portalConfig/**`、`/ss/config/map*` | `ss_sys_dict`、`ss_sys_office`、`ss_sys_oauth_client_details`、`ss_sys_roles_{base_layers,clients,depts,layers,stations,systems}`、`ss_sys_users_stations`、`sys_portal_config`、`ss_config_map_base_layer`、`ss_config_map_layer` |
| P1 | 日志名不一致 | `/sysLog/**` 与“操作日志”菜单 | Controller 用 `ss_sys_log`，demo 只有 `ss_sys_operation_log`；`/sysLog` 缺表，认证审计写入另一张表 |
| P1 | 网格与空间分析 | `/gridset/**`、`/contour/**` | `bixww_gridset`、`eis_sndt_rainforecast` |
| P2 | 灾害与消息配置 | `/emergencyplan/**`、`/SsDangerAreaInfo/**`、`/ssdutyuser/**`、`/ss/message*`、`/ss/ruleAct/**` | `ss_emergency_plan`、`ss_dangerarea_info`、`ss_duty_user`、`ss_message_*`、`ss_rule_act`、`ss_warn_config` |

补充风险：`st_river_r` 已建表但 0 行，`/sl/stRiverR/**` 与 `/stats/river/**` 虽不会报缺表，却无演示数据；`SsRuleTriggerController` 无方法级映射；若把 GET 写入端点纳入自动化测试，需特别隔离 `/fcst/planRelStation/save*`、`/ss/duty/warn/log/updateHandleStatus` 和通知升级取消端点。

## 4. admin / operator / viewer 初始化核验

仅核验账号、角色、状态和授权数量；不输出密码或密码哈希。

| 账号 | 角色 | 状态 | 锁定 | 用户 ID | 角色 ID | 菜单授权数 |
|---|---|---:|---:|---|---|---:|
| `admin` | 演示管理员 | 1 | 0 | `user_admin` | `role_admin` | 82 |
| `operator` | 站点操作员 | 1 | 0 | `user_operator` | `role_operator` | 6 |
| `viewer` | 只读观察员 | 1 | 0 | `user_viewer` | `role_viewer` | 2 |

三者均关联 `dept_demo`；operator/viewer 另有 `ss_sys_data_policy` 记录。当前数据库角色仅有连接角色 `water`，三个业务账号是 `ss_sys_user` 业务用户，不是 PostgreSQL 登录角色。

## 总结

本次共梳理 158 个有方法映射的 Controller、719 个端点。当前 demo 库仅 16 张业务表，核心测站、曲线和视频组织可支撑演示，但雨情、水库、土壤、蒸发、IoT、通知、预报、AI、公众号及多项系统配置缺表，P0 菜单链路很可能直接报错。admin/operator/viewer 均已初始化且状态正常；报告未输出任何密码。
