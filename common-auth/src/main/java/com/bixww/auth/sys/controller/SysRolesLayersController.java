package com.bixww.auth.sys.controller;

import com.bixww.auth.sys.model.SysRolesLayers;
import com.bixww.auth.sys.service.SysRolesLayersService;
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
 * 角色-图层关联Controller
 */
@RestController
@Api(tags = "SysRolesLayersController", description = "角色图层关联管理")
@RequestMapping(value = "/sysRolesLayers")
public class SysRolesLayersController {

    @Autowired
    private SysRolesLayersService sysRolesLayersService;

    @ApiOperation("根据角色ID查询关联的图层列表")
    @RequestMapping(value = "/listByRole/{roleId}", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SysRolesLayers>> listByRole(@PathVariable String roleId) {
        List<SysRolesLayers> list = sysRolesLayersService.list(roleId);
        return CommonResult.success(list);
    }

    @ApiOperation("批量保存角色-图层关联（覆盖式）")
    @RequestMapping(value = "/saveBatch", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> saveBatch(@RequestBody Map<String, Object> params) {
        String roleId = (String) params.get("roleId");
        @SuppressWarnings("unchecked")
        List<Number> layerIdNumbers = (List<Number>) params.get("layerIds");
        if (roleId == null || roleId.isEmpty()) {
            return CommonResult.failed("角色ID不能为空");
        }
        List<Long> layerIds = layerIdNumbers == null ? Collections.emptyList() :
                layerIdNumbers.stream().map(Number::longValue).collect(Collectors.toList());
        int count = sysRolesLayersService.saveBatch(roleId, layerIds);
        return CommonResult.success(count);
    }

    @ApiOperation("根据角色ID删除所有图层关联")
    @RequestMapping(value = "/deleteByRole", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> deleteByRole(@RequestBody Map<String, String> params) {
        String roleId = params.get("roleId");
        if (roleId == null || roleId.isEmpty()) {
            return CommonResult.failed("角色ID不能为空");
        }
        int count = sysRolesLayersService.deleteByRoleId(roleId);
        return CommonResult.success(count);
    }
}
