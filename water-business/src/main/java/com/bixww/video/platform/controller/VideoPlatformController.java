package com.bixww.video.platform.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.auth.core.util.SecurityUtils;
import com.bixww.video.org.mapper.SsVideoOrgMapper;
import com.bixww.video.org.model.SsVideoOrg;
import com.bixww.video.platform.mapper.SsVideoPlatformMapper;
import com.bixww.video.platform.model.SsVideoPlatform;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.Data;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

/**
 * 三方视频平台接入与设备同步。
 * <p>
 * 对应「三方同步管理」视图：平台配置 CRUD → 连接测试（返回远端机构/设备清单，当前为
 * 可用性校验 + 空清单占位，真实平台 SDK 接入后替换 fetchRemote）→ 勾选设备同步入库。
 * </p>
 */
@Api(tags = "三方视频平台同步")
@RestController
@RequestMapping("/video/platform")
public class VideoPlatformController {

    private static final String SECRET_MASK = "******";
    private static final String SYNC_LOG_MODULE = "VIDEO_PLATFORM_SYNC";

    @Resource
    private SsVideoPlatformMapper platformMapper;

    @Resource
    private SsVideoOrgMapper orgMapper;

    @Resource
    private JdbcTemplate jdbcTemplate;

    // ================= 平台配置 CRUD =================

    @ApiOperation("平台配置列表")
    @GetMapping("/list")
    @PreAuthorize("@pms.hasPermission('video:platform:list')")
    public CommonResult<List<SsVideoPlatform>> list() {
        List<SsVideoPlatform> list = platformMapper.selectList(
                new LambdaQueryWrapper<SsVideoPlatform>().orderByDesc(SsVideoPlatform::getCreateTime));
        for (SsVideoPlatform platform : list) {
            if (platform.getAppSecret() != null) {
                platform.setAppSecret(SECRET_MASK);
            }
        }
        return CommonResult.success(list);
    }

    @ApiOperation("保存平台配置")
    @PostMapping("/save")
    @PreAuthorize("@pms.hasPermission('video:platform:save')")
    public CommonResult<Integer> save(@RequestBody SsVideoPlatform platform) {
        if (platform.getId() == null || platform.getId().isEmpty()) {
            platform.setId("vp_" + UUID.randomUUID().toString().replace("-", ""));
            platform.setCreateTime(new Date());
            return CommonResult.success(platformMapper.insert(platform));
        }
        SsVideoPlatform existing = platformMapper.selectById(platform.getId());
        if (existing != null && (platform.getAppSecret() == null || SECRET_MASK.equals(platform.getAppSecret()))) {
            platform.setAppSecret(existing.getAppSecret());
        }
        return CommonResult.success(platformMapper.updateById(platform));
    }

    @ApiOperation("删除平台配置")
    @PostMapping("/delete")
    @PreAuthorize("@pms.hasPermission('video:platform:delete')")
    public CommonResult<Integer> delete(@RequestBody SsVideoPlatform platform) {
        return CommonResult.success(platformMapper.deleteById(platform.getId()));
    }

    // ================= 连接与同步 =================

    @Data
    public static class RemoteNode {
        private String remoteId;
        private String name;
        private List<RemoteNode> children = new ArrayList<>();
    }

    @Data
    public static class RemoteCamera {
        private String remoteId;
        private String name;
        private String deviceType;
        private String ip;
        private String channelNo;
        private Integer status;
        /** 是否已同步到本地 */
        private Boolean synced;
    }

    @Data
    public static class ConnectResult {
        private boolean ok;
        private String message;
        private List<RemoteNode> orgTree = new ArrayList<>();
        private List<RemoteCamera> cameras = new ArrayList<>();
    }

    @ApiOperation("连接测试并获取远端机构/设备（SDK 接入前返回连接校验+空清单）")
    @PostMapping("/connect")
    @PreAuthorize("@pms.hasPermission('video:platform:connect')")
    public CommonResult<ConnectResult> connect(@RequestBody SsVideoPlatform platform) {
        ConnectResult result = new ConnectResult();
        // 可用性校验：平台配置完整性（真实握手在各平台 SDK 接入后补充）
        if (platform.getHost() == null || platform.getHost().trim().isEmpty()) {
            result.setOk(false);
            result.setMessage("平台地址不能为空");
            return CommonResult.success(result);
        }
        if (platform.getAppKey() == null || platform.getAppKey().trim().isEmpty()) {
            result.setOk(false);
            result.setMessage("AppKey/账号不能为空");
            return CommonResult.success(result);
        }
        result.setOk(true);
        result.setMessage("连接校验通过（SDK 接入后将返回真实机构树与设备清单）");
        return CommonResult.success(result);
    }

    @Data
    public static class SyncRequest {
        private SsVideoPlatform platform;
        private List<RemoteCamera> cameras;
        private String parentOrgId;
        private String operator;
    }

    @ApiOperation("同步选中设备到本地组织树")
    @PostMapping("/sync")
    @PreAuthorize("@pms.hasPermission('video:platform:sync')")
    @Transactional(rollbackFor = Exception.class)
    public CommonResult<Map<String, Object>> sync(@RequestBody SyncRequest request) {
        List<RemoteCamera> cameras = request.getCameras() == null ? Collections.emptyList() : request.getCameras();
        if (cameras.isEmpty()) {
            return CommonResult.failed("请先勾选需要同步的资源");
        }
        // 同步目标父机构（默认根）
        String parentId = request.getParentOrgId();
        if (parentId == null || parentId.trim().isEmpty()) {
            SsVideoOrg root = ensureRoot();
            parentId = root.getId();
        }
        String platformType = request.getPlatform() == null ? "nvr" : request.getPlatform().getPlatformType();

        int success = 0;
        for (RemoteCamera cam : cameras) {
            // 以 remoteId+platform 幂等去重
            Integer exist = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM ss_video_org WHERE channel_no = ? AND platform_type = ?",
                    Integer.class, cam.getRemoteId(), platformType);
            if (exist != null && exist > 0) {
                continue;
            }
            SsVideoOrg node = new SsVideoOrg();
            node.setId("vo_" + UUID.randomUUID().toString().replace("-", ""));
            node.setParentId(parentId);
            node.setName(cam.getName());
            node.setNodeType("device");
            node.setPlatformType(platformType);
            node.setDeviceType(cam.getDeviceType());
            node.setChannelNo(cam.getRemoteId());
            node.setIp(cam.getIp());
            node.setStatus(cam.getStatus() == null ? 1 : cam.getStatus());
            node.setSort(0);
            node.setCreateTime(new Date());
            orgMapper.insert(node);
            success++;
        }
        // 更新平台同步时间 + 记录同步日志
        if (request.getPlatform() != null && request.getPlatform().getId() != null) {
            jdbcTemplate.update("UPDATE ss_video_platform SET last_sync_time = CURRENT_TIMESTAMP WHERE id = ?",
                    request.getPlatform().getId());
            Map<String, Object> syncLog = new LinkedHashMap<>();
            syncLog.put("platform_id", request.getPlatform().getId());
            syncLog.put("platform_type", platformType);
            syncLog.put("total_count", cameras.size());
            syncLog.put("success_count", success);
            syncLog.put("fail_count", cameras.size() - success);
            syncLog.put("operator", currentOperator(request.getOperator()));
            jdbcTemplate.update(
                    "INSERT INTO ss_sys_operation_log (module, operation, request_uri, request_method, response_data, log_type, status, create_time)"
                            + " VALUES (?, 'SYNC', '/video/platform/sync', 'POST', ?, 'CREATE', '1', CURRENT_TIMESTAMP)",
                    SYNC_LOG_MODULE, JSONObject.toJSONString(syncLog));
        }
        Map<String, Object> ret = new HashMap<>();
        ret.put("total", cameras.size());
        ret.put("success", success);
        ret.put("skipped", cameras.size() - success);
        return CommonResult.success(ret);
    }

    @ApiOperation("同步历史记录")
    @GetMapping("/syncLogs")
    @PreAuthorize("@pms.hasPermission('video:platform:syncLogs')")
    public CommonResult<List<Map<String, Object>>> syncLogs() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT id, response_data, create_time FROM ss_sys_operation_log"
                        + " WHERE module = ? ORDER BY create_time DESC LIMIT 100", SYNC_LOG_MODULE);
        List<Map<String, Object>> logs = new ArrayList<>(rows.size());
        for (Map<String, Object> row : rows) {
            Map<String, Object> log = JSONObject.parseObject(String.valueOf(row.get("response_data")), Map.class);
            log.put("id", row.get("id"));
            log.put("create_time", row.get("create_time"));
            logs.add(log);
        }
        return CommonResult.success(logs);
    }

    private String currentOperator(String fallback) {
        com.bixww.auth.core.service.OauthUser user = SecurityUtils.getUser();
        return user == null ? fallback : user.getUsername();
    }

    private SsVideoOrg ensureRoot() {
        List<SsVideoOrg> roots = orgMapper.selectList(
                new LambdaQueryWrapper<SsVideoOrg>().isNull(SsVideoOrg::getParentId).eq(SsVideoOrg::getNodeType, "org"));
        if (!roots.isEmpty()) {
            return roots.get(0);
        }
        orgMapper.insertRootIfAbsent();
        return orgMapper.selectById("v_org_root");
    }
}
