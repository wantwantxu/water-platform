package com.bixww.auth.sys.controller;

import com.bixww.auth.sys.model.SysRolesSystems;
import com.bixww.auth.sys.service.SysRolesSystemsService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 角色-系统关联Controller
 */
@RestController
@Api(tags = "SysRolesSystemsController", description = "角色系统关联管理")
@RequestMapping(value = "/sysRolesSystems")
public class SysRolesSystemsController {

    @Autowired
    private SysRolesSystemsService sysRolesSystemsService;

    @ApiOperation("根据角色ID查询关联的系统列表")
    @RequestMapping(value = "/listByRole/{roleId}", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SysRolesSystems>> listByRole(@PathVariable String roleId) {
        List<SysRolesSystems> list = sysRolesSystemsService.list(roleId);
        return CommonResult.success(list);
    }

    @ApiOperation("批量保存角色-系统关联（覆盖式）")
    @RequestMapping(value = "/saveBatch", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> saveBatch(@RequestBody Map<String, Object> params) {
        String roleId = (String) params.get("roleId");
        @SuppressWarnings("unchecked")
        List<String> systemIds = (List<String>) params.get("systemIds");
        if (roleId == null || roleId.isEmpty()) {
            return CommonResult.failed("角色ID不能为空");
        }
        if (systemIds == null) {
            systemIds = Collections.emptyList();;
        }
        int count = sysRolesSystemsService.saveBatch(roleId, systemIds);
        return CommonResult.success(count);
    }

    @ApiOperation("根据角色ID删除所有系统关联")
    @RequestMapping(value = "/deleteByRole", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> deleteByRole(@RequestBody Map<String, String> params) {
        String roleId = params.get("roleId");
        if (roleId == null || roleId.isEmpty()) {
            return CommonResult.failed("角色ID不能为空");
        }
        int count = sysRolesSystemsService.deleteByRoleId(roleId);
        return CommonResult.success(count);
    }
}
