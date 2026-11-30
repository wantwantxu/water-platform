package com.bixww.video.org.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.auth.core.context.DataScopeContext;
import com.bixww.video.org.mapper.SsVideoOrgMapper;
import com.bixww.video.org.model.SsVideoOrg;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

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
    private SsVideoOrgMapper orgMapper;

    @ApiOperation("组织/设备树（含各机构设备数）")
    @GetMapping("/tree")
    @PreAuthorize("@pms.hasPermission('video:org:tree')")
    public CommonResult<List<SsVideoOrg>> tree() {
        List<SsVideoOrg> all = orgMapper.selectList(
                new LambdaQueryWrapper<SsVideoOrg>().orderByAsc(SsVideoOrg::getSort).orderByAsc(SsVideoOrg::getId));
        if (!DataScopeContext.isSuperAdmin()) {
            Set<String> allowedStcds = DataScopeContext.getAllowedStcds();
            if (allowedStcds == null || allowedStcds.isEmpty()) {
                return CommonResult.success(Collections.emptyList());
            }
            Map<String, SsVideoOrg> nodesById = all.stream()
                    .collect(Collectors.toMap(SsVideoOrg::getId, node -> node, (left, right) -> left, LinkedHashMap::new));
            Set<String> visibleIds = new HashSet<>();
            for (SsVideoOrg node : all) {
                if ("device".equals(node.getNodeType()) && allowedStcds.contains(node.getStcd())) {
                    SsVideoOrg current = node;
                    Set<String> visited = new HashSet<>();
                    while (current != null && current.getId() != null && visited.add(current.getId())) {
                        visibleIds.add(current.getId());
                        current = nodesById.get(current.getParentId());
                    }
                }
            }
            all = all.stream().filter(node -> visibleIds.contains(node.getId())).collect(Collectors.toList());
        }
        // 每个机构节点挂直接设备数
        Map<String, Long> countByParent = all.stream()
                .filter(n -> "device".equals(n.getNodeType()))
                .collect(Collectors.groupingBy(n -> n.getParentId() == null ? "" : n.getParentId(), Collectors.counting()));
        all.forEach(n -> n.setDeviceCount(countByParent.getOrDefault(n.getId(), 0L)));

        Map<String, List<SsVideoOrg>> byParent = all.stream()
                .collect(Collectors.groupingBy(n -> n.getParentId() == null ? "" : n.getParentId()));
        List<SsVideoOrg> roots = byParent.getOrDefault("", Collections.emptyList());
        Set<String> visited = new HashSet<>();
        roots.forEach(r -> attachChildren(r, byParent, visited));
        return CommonResult.success(roots);
    }

    private void attachChildren(SsVideoOrg node, Map<String, List<SsVideoOrg>> byParent, Set<String> visited) {
        if (node.getId() == null || !visited.add(node.getId())) {
            node.setChildren(Collections.emptyList());
            return;
        }
        List<SsVideoOrg> children = byParent.getOrDefault(node.getId(), Collections.emptyList());
        node.setChildren(children);
        children.forEach(c -> attachChildren(c, byParent, visited));
    }

    @ApiOperation("新增/修改机构或设备")
    @PostMapping("/save")
    @PreAuthorize("@pms.hasPermission('video:org:save')")
    public CommonResult<Integer> save(@RequestBody SsVideoOrg node) {
        if (node.getId() == null || node.getId().isEmpty()) {
            node.setId("vo_" + UUID.randomUUID().toString().replace("-", ""));
            if (node.getCreateTime() == null) {
                node.setCreateTime(new Date());
            }
            return CommonResult.success(orgMapper.insert(node));
        }
        return CommonResult.success(orgMapper.updateById(node));
    }

    @ApiOperation("删除节点（级联删除子树）")
    @PostMapping("/delete")
    @PreAuthorize("@pms.hasPermission('video:org:delete')")
    @Transactional(rollbackFor = Exception.class)
    public CommonResult<Integer> delete(@RequestBody SsVideoOrg node) {
        List<SsVideoOrg> all = orgMapper.selectList(null);
        Map<String, List<SsVideoOrg>> childrenByParent = all.stream()
                .collect(Collectors.groupingBy(child -> child.getParentId() == null ? "" : child.getParentId()));
        Map<String, SsVideoOrg> nodesById = all.stream()
                .collect(Collectors.toMap(SsVideoOrg::getId, item -> item, (left, right) -> left, LinkedHashMap::new));
        List<String> ids = new ArrayList<>();
        List<SsVideoOrg> subtree = new ArrayList<>();
        collectSubTree(node.getId(), nodesById, childrenByParent, subtree, new HashSet<>());
        subtree.forEach(item -> ids.add(item.getId()));
        if (!DataScopeContext.isSuperAdmin()) {
            Set<String> allowedStcds = DataScopeContext.getAllowedStcds();
            for (SsVideoOrg item : subtree) {
                if ("device".equals(item.getNodeType())
                        && (allowedStcds == null || !allowedStcds.contains(item.getStcd()))) {
                    throw new AccessDeniedException("无权删除该站点或未分配站点的视频设备");
                }
            }
        }
        if (!ids.isEmpty()) {
            orgMapper.deleteBatchIds(ids);
        }
        return CommonResult.success(ids.size());
    }

    private void collectSubTree(String id, Map<String, SsVideoOrg> nodesById,
                                Map<String, List<SsVideoOrg>> childrenByParent,
                                List<SsVideoOrg> out, Set<String> visited) {
        if (id == null || !visited.add(id)) {
            return;
        }
        SsVideoOrg node = nodesById.get(id);
        if (node == null) {
            return;
        }
        out.add(node);
        childrenByParent.getOrDefault(id, Collections.emptyList())
                .forEach(child -> collectSubTree(child.getId(), nodesById, childrenByParent, out, visited));
    }
}
