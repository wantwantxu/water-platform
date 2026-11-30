package com.bixww.auth.sys.controller;

import com.bixww.auth.sys.model.SysRolesBaseLayers;
import com.bixww.auth.sys.service.SysRolesBaseLayersService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 角色-底图关联Controller
 */
@RestController
@Api(tags = "SysRolesBaseLayersController", description = "角色底图关联管理")
@RequestMapping(value = "/sysRolesBaseLayers")
public class SysRolesBaseLayersController {

    @Autowired
    private SysRolesBaseLayersService sysRolesBaseLayersService;

    @ApiOperation("根据角色ID查询关联的底图列表")
    @RequestMapping(value = "/listByRole/{roleId}", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SysRolesBaseLayers>> listByRole(@PathVariable String roleId) {
        List<SysRolesBaseLayers> list = sysRolesBaseLayersService.list(roleId);
        return CommonResult.success(list);
    }

    @ApiOperation("批量保存角色-底图关联（覆盖式）")
    @RequestMapping(value = "/saveBatch", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> saveBatch(@RequestBody Map<String, Object> params) {
        String roleId = (String) params.get("roleId");
        @SuppressWarnings("unchecked")
        List<Number> baseLayerIdNumbers = (List<Number>) params.get("baseLayerIds");
        if (roleId == null || roleId.isEmpty()) {
            return CommonResult.failed("角色ID不能为空");
        }
        List<Long> baseLayerIds = baseLayerIdNumbers == null ? Collections.emptyList() :
                baseLayerIdNumbers.stream().map(Number::longValue).collect(Collectors.toList());
        int count = sysRolesBaseLayersService.saveBatch(roleId, baseLayerIds);
        return CommonResult.success(count);
    }

    @ApiOperation("根据角色ID删除所有底图关联")
    @RequestMapping(value = "/deleteByRole", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> deleteByRole(@RequestBody Map<String, String> params) {
        String roleId = params.get("roleId");
        if (roleId == null || roleId.isEmpty()) {
            return CommonResult.failed("角色ID不能为空");
        }
        int count = sysRolesBaseLayersService.deleteByRoleId(roleId);
        return CommonResult.success(count);
    }
}
