package com.bixww.auth.sys.controller;

import com.bixww.auth.sys.model.SysUsersRoles;
import com.bixww.auth.sys.service.SysUserService;
import com.bixww.auth.sys.service.SysUsersRolesService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 用户角色关联Controller
 */
@Controller
@Api(tags = "sysUsersRoles", description = "用户角色关联")
@RequestMapping(value = "/sysUsersRoles")
public class SysUsersRolesController {

    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private SysUsersRolesService sysUsersRolesService;

    @ApiOperation("得到用户关联的角色ID")
    @RequestMapping(value = "/list/{userId}", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SysUsersRoles>> listRoles(@PathVariable String userId) {
        List<SysUsersRoles> list = sysUsersRolesService.listByUserId(userId);
        return CommonResult.success(list);
    }

    @ApiOperation("新增单条用户角色关联")
    @RequestMapping(value = "/save", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> save(@RequestBody SysUsersRoles sysUsersRoles) {
        int count = sysUsersRolesService.insert(sysUsersRoles);
        return CommonResult.success(count);
    }

    @ApiOperation("批量保存用户角色关联（覆盖式）")
    @RequestMapping(value = "/saveBatch", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> saveBatch(@RequestBody Map<String, Object> params) {
        String userId = (String) params.get("userId");
        @SuppressWarnings("unchecked")
        List<String> roleIds = (List<String>) params.get("roleIds");
        if (userId == null || userId.isEmpty()) {
            return CommonResult.failed("用户ID不能为空");
        }
        if (roleIds == null) {
            roleIds = Collections.emptyList();
        }
        int count = sysUsersRolesService.saveBatch(userId, roleIds);
        return CommonResult.success(count);
    }
}
