package com.bixww.auth.sys.controller;

import com.bixww.auth.sys.model.SysRolesDepts;
import com.bixww.auth.sys.service.SysRolesDeptsService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 角色-部门关联Controller
 */
@RestController
@Api(tags = "SysRolesDeptsController", description = "角色部门关联管理")
@RequestMapping(value = "/sysRolesDepts")
public class SysRolesDeptsController {

    @Autowired
    private SysRolesDeptsService sysRolesDeptsService;

    @ApiOperation("根据角色ID查询关联的部门列表")
    @RequestMapping(value = "/listByRole/{roleId}", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SysRolesDepts>> listByRole(@PathVariable String roleId) {
        List<SysRolesDepts> list = sysRolesDeptsService.list(roleId);
        return CommonResult.success(list);
    }

    @ApiOperation("批量保存角色-部门关联（覆盖式）")
    @RequestMapping(value = "/saveBatch", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> saveBatch(@RequestBody Map<String, Object> params) {
        String roleId = (String) params.get("roleId");
        @SuppressWarnings("unchecked")
        List<String> deptIds = (List<String>) params.get("deptIds");
        if (roleId == null || roleId.isEmpty()) {
            return CommonResult.failed("角色ID不能为空");
        }
        if (deptIds == null) {
            deptIds = Collections.emptyList();
        }
        int count = sysRolesDeptsService.saveBatch(roleId, deptIds);
        return CommonResult.success(count);
    }

    @ApiOperation("根据角色ID删除所有部门关联")
    @RequestMapping(value = "/deleteByRole", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> deleteByRole(@RequestBody Map<String, String> params) {
        String roleId = params.get("roleId");
        if (roleId == null || roleId.isEmpty()) {
            return CommonResult.failed("角色ID不能为空");
        }
        int count = sysRolesDeptsService.deleteByRoleId(roleId);
        return CommonResult.success(count);
    }
}
