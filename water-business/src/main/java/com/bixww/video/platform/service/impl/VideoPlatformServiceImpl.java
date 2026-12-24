package com.bixww.video.platform.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.bixww.auth.core.service.OauthUser;
import com.bixww.auth.core.util.SecurityUtils;
import com.bixww.auth.sys.mapper.SsSysOperationLogMapper;
import com.bixww.auth.sys.model.SsSysOperationLog;
import com.bixww.video.org.mapper.SsVideoOrgMapper;
import com.bixww.video.org.model.SsVideoOrg;
import com.bixww.video.platform.dto.VideoPlatformConnectResult;
import com.bixww.video.platform.dto.VideoPlatformRemoteCamera;
import com.bixww.video.platform.dto.VideoPlatformSyncRequest;
import com.bixww.video.platform.mapper.SsVideoPlatformMapper;
import com.bixww.video.platform.model.SsVideoPlatform;
import com.bixww.video.platform.service.VideoPlatformService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class VideoPlatformServiceImpl implements VideoPlatformService {

    private static final String SECRET_MASK = "******";
    private static final String SYNC_LOG_MODULE = "VIDEO_PLATFORM_SYNC";

    @Resource
    private SsVideoPlatformMapper platformMapper;

    @Resource
    private SsVideoOrgMapper orgMapper;

    @Resource
    private SsSysOperationLogMapper operationLogMapper;

    @Override
    public List<SsVideoPlatform> list() {
        List<SsVideoPlatform> list = platformMapper.listLatestFirst();
        for (SsVideoPlatform platform : list) {
            if (platform.getAppSecret() != null) {
                platform.setAppSecret(SECRET_MASK);
            }
        }
        return list;
    }

    @Override
    public int save(SsVideoPlatform platform) {
        if (platform.getId() == null || platform.getId().isEmpty()) {
            platform.setId("vp_" + UUID.randomUUID().toString().replace("-", ""));
            platform.setCreateTime(new Date());
            return platformMapper.insert(platform);
        }
        SsVideoPlatform existing = platformMapper.selectById(platform.getId());
        if (existing != null && (platform.getAppSecret() == null || SECRET_MASK.equals(platform.getAppSecret()))) {
            platform.setAppSecret(existing.getAppSecret());
        }
        return platformMapper.updateById(platform);
    }

    @Override
    public int delete(String id) {
        return platformMapper.deleteById(id);
    }

    @Override
    public VideoPlatformConnectResult connect(SsVideoPlatform platform) {
        VideoPlatformConnectResult result = new VideoPlatformConnectResult();
        // 可用性校验：平台配置完整性（真实握手在各平台 SDK 接入后补充）
        if (platform.getHost() == null || platform.getHost().trim().isEmpty()) {
            result.setOk(false);
            result.setMessage("平台地址不能为空");
            return result;
        }
        if (platform.getAppKey() == null || platform.getAppKey().trim().isEmpty()) {
            result.setOk(false);
            result.setMessage("AppKey/账号不能为空");
            return result;
        }
        result.setOk(true);
        result.setMessage("连接校验通过（SDK 接入后将返回真实机构树与设备清单）");
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> sync(VideoPlatformSyncRequest request) {
        List<VideoPlatformRemoteCamera> cameras = request.getCameras() == null
                ? Collections.emptyList() : request.getCameras();
        // 同步目标父机构（默认根）
        String parentId = request.getParentOrgId();
        if (parentId == null || parentId.trim().isEmpty()) {
            SsVideoOrg root = ensureRoot();
            parentId = root.getId();
        }
        String platformType = request.getPlatform() == null ? "nvr" : request.getPlatform().getPlatformType();

        int success = 0;
        for (VideoPlatformRemoteCamera cam : cameras) {
            // 以 remoteId+platform 幂等去重
            Long exist = orgMapper.countByChannelNoAndPlatform(cam.getRemoteId(), platformType);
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
            SsVideoPlatform syncUpdate = new SsVideoPlatform();
            syncUpdate.setId(request.getPlatform().getId());
            syncUpdate.setLastSyncTime(new Date());
            platformMapper.updateById(syncUpdate);
            Map<String, Object> syncLog = new LinkedHashMap<>();
            syncLog.put("platform_id", request.getPlatform().getId());
            syncLog.put("platform_type", platformType);
            syncLog.put("total_count", cameras.size());
            syncLog.put("success_count", success);
            syncLog.put("fail_count", cameras.size() - success);
            syncLog.put("operator", currentOperator(request.getOperator()));
            SsSysOperationLog logEntity = new SsSysOperationLog();
            logEntity.setModule(SYNC_LOG_MODULE);
            logEntity.setOperation("SYNC");
            logEntity.setRequestUri("/video/platform/sync");
            logEntity.setRequestMethod("POST");
            logEntity.setResponseData(JSONObject.toJSONString(syncLog));
            logEntity.setLogType("CREATE");
            logEntity.setStatus("1");
            logEntity.setCreateTime(LocalDateTime.now());
            operationLogMapper.insert(logEntity);
        }
        Map<String, Object> ret = new HashMap<>();
        ret.put("total", cameras.size());
        ret.put("success", success);
        ret.put("skipped", cameras.size() - success);
        return ret;
    }

    @Override
    public List<Map<String, Object>> syncLogs() {
        List<SsSysOperationLog> rows = operationLogMapper.listRecentByModule(SYNC_LOG_MODULE, 100);
        List<Map<String, Object>> logs = new ArrayList<>(rows.size());
        for (SsSysOperationLog row : rows) {
            Map<String, Object> log = JSONObject.parseObject(String.valueOf(row.getResponseData()), Map.class);
            if (log == null) {
                log = new LinkedHashMap<>();
            }
            log.put("id", row.getId());
            log.put("create_time", row.getCreateTime());
            logs.add(log);
        }
        return logs;
    }

    private String currentOperator(String fallback) {
        OauthUser user = SecurityUtils.getUser();
        return user == null ? fallback : user.getUsername();
    }

    private SsVideoOrg ensureRoot() {
        List<SsVideoOrg> roots = orgMapper.listRootOrgs();
        if (!roots.isEmpty()) {
            return roots.get(0);
        }
        orgMapper.insertRootIfAbsent();
        return orgMapper.selectById("v_org_root");
    }
}
