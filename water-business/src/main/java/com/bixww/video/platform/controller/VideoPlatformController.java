package com.bixww.video.platform.controller;

import com.bixww.video.platform.dto.VideoPlatformConnectResult;
import com.bixww.video.platform.dto.VideoPlatformRemoteCamera;
import com.bixww.video.platform.dto.VideoPlatformSyncRequest;
import com.bixww.video.platform.model.SsVideoPlatform;
import com.bixww.video.platform.service.VideoPlatformService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;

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

    @Resource
    private VideoPlatformService videoPlatformService;

    // ================= 平台配置 CRUD =================

    @ApiOperation("平台配置列表")
    @GetMapping("/list")
    @PreAuthorize("@pms.hasPermission('video:platform:list')")
    public CommonResult<List<SsVideoPlatform>> list() {
        return CommonResult.success(videoPlatformService.list());
    }

    @ApiOperation("保存平台配置")
    @PostMapping("/save")
    @PreAuthorize("@pms.hasPermission('video:platform:save')")
    public CommonResult<Integer> save(@RequestBody SsVideoPlatform platform) {
        return CommonResult.success(videoPlatformService.save(platform));
    }

    @ApiOperation("删除平台配置")
    @PostMapping("/delete")
    @PreAuthorize("@pms.hasPermission('video:platform:delete')")
    public CommonResult<Integer> delete(@RequestBody SsVideoPlatform platform) {
        return CommonResult.success(videoPlatformService.delete(platform.getId()));
    }

    // ================= 连接与同步 =================

    @ApiOperation("连接测试并获取远端机构/设备（SDK 接入前返回连接校验+空清单）")
    @PostMapping("/connect")
    @PreAuthorize("@pms.hasPermission('video:platform:connect')")
    public CommonResult<VideoPlatformConnectResult> connect(@RequestBody SsVideoPlatform platform) {
        return CommonResult.success(videoPlatformService.connect(platform));
    }

    @ApiOperation("同步选中设备到本地组织树")
    @PostMapping("/sync")
    @PreAuthorize("@pms.hasPermission('video:platform:sync')")
    public CommonResult<Map<String, Object>> sync(@RequestBody VideoPlatformSyncRequest request) {
        List<VideoPlatformRemoteCamera> cameras = request.getCameras() == null
                ? Collections.emptyList() : request.getCameras();
        if (cameras.isEmpty()) {
            return CommonResult.failed("请先勾选需要同步的资源");
        }
        return CommonResult.success(videoPlatformService.sync(request));
    }

    @ApiOperation("同步历史记录")
    @GetMapping("/syncLogs")
    @PreAuthorize("@pms.hasPermission('video:platform:syncLogs')")
    public CommonResult<List<Map<String, Object>>> syncLogs() {
        return CommonResult.success(videoPlatformService.syncLogs());
    }
}
