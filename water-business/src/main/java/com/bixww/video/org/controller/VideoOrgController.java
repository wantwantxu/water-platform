package com.bixww.video.org.controller;

import com.bixww.video.org.model.SsVideoOrg;
import com.bixww.video.org.service.VideoOrgService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 视频组织/设备管理。
 * <p>
 * 实时监控视图的左侧组织树（机构→摄像机）与设备增删改查。
 * 机构与设备同表存储（node_type 区分），列表接口直接返回树。
 * </p>
 */
@Api(tags = "视频组织与设备")
@RestController
@RequestMapping("/video/org")
public class VideoOrgController {

    @Resource
    private VideoOrgService videoOrgService;

    @ApiOperation("组织/设备树（含各机构设备数）")
    @GetMapping("/tree")
    @PreAuthorize("@pms.hasPermission('video:org:tree')")
    public CommonResult<List<SsVideoOrg>> tree() {
        return CommonResult.success(videoOrgService.tree());
    }

    @ApiOperation("新增/修改机构或设备")
    @PostMapping("/save")
    @PreAuthorize("@pms.hasPermission('video:org:save')")
    public CommonResult<Integer> save(@RequestBody SsVideoOrg node) {
        return CommonResult.success(videoOrgService.save(node));
    }

    @ApiOperation("删除节点（级联删除子树）")
    @PostMapping("/delete")
    @PreAuthorize("@pms.hasPermission('video:org:delete')")
    public CommonResult<Integer> delete(@RequestBody SsVideoOrg node) {
        return CommonResult.success(videoOrgService.delete(node));
    }
}
