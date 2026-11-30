package com.bixww.auth.sys.controller;

import com.bixww.auth.sys.model.SysUser;
import com.bixww.auth.sys.model.SysUsersDepts;
import com.bixww.auth.sys.service.SysUsersDeptsService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author water-platform
 * @description sys_users_deptsController
 * @date 2020-05-10 23:37:11
 */
@Controller
@Api(tags = "sysUsersDepts", description = "sys_users_depts")
@RequestMapping(value = "/sysUsersDepts")
public class SysUsersDeptsController {

    @Autowired
    private SysUsersDeptsService sysUsersDeptsService;

    @ApiOperation("sys_users_depts分页查询")
    @RequestMapping(value = "/list/{userId}", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SysUsersDepts>> list(@PathVariable String userId) {
        List<SysUsersDepts> list = sysUsersDeptsService.listByUserId(userId);
        return CommonResult.success(list);
    }


    /**
     * 根据部门ID查询用户列表
     */
    @GetMapping("/listUsersByDeptId/{deptId}")
    public CommonResult<List<SysUser>> listUsersByDeptId(@PathVariable String deptId) {
        return CommonResult.success(sysUsersDeptsService.listUsersByDeptId(deptId));
    }

    /**
     * 新增
     *
     * @author water-platform
     * @date 2020/05/10
     **/
    @ApiOperation("sys_users_depts新增")
    @RequestMapping("/save")
    @ResponseBody
    public CommonResult<Integer> save(@RequestBody SysUsersDepts sysUsersDepts) {
        int count = sysUsersDeptsService.insert(sysUsersDepts);
        return CommonResult.success(count);
    }

    /**
     * 刪除
     *
     * @author water-platform
     * @date 2020/05/10
     **/
    @ApiOperation("sys_users_depts删除")
    @RequestMapping("/delete")
    @ResponseBody
    public CommonResult<Integer> delete(@RequestBody SysUsersDepts sysUsersDepts) {
        int count = sysUsersDeptsService.delete(sysUsersDepts);
        return CommonResult.success(count);
    }

}
