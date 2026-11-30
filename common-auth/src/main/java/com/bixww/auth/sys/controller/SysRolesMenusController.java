package com.bixww.auth.sys.controller;

import com.bixww.auth.sys.model.SysRolesMenus;
import com.bixww.auth.sys.query.SysRolesMenusQuery;
import com.bixww.auth.sys.service.SysRolesMenusService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author water-platform
 * @description 角色菜单关联Controller
 * @date 2020-05-16 23:02:18
 */
@Controller
@Api(tags = "sysRolesMenus", description = "角色菜单关联")
@RequestMapping(value = "/sysRolesMenus")
public class SysRolesMenusController {

    @Autowired
    private SysRolesMenusService sysRolesMenusService;

    @ApiOperation("角色菜单关联表查询")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SysRolesMenus>> list(@RequestParam String roleId) {
        List<SysRolesMenus> list = sysRolesMenusService.list(roleId);
        return CommonResult.success(list);
    }

    /**
     * 新增
     *
     * @author water-platform
     * @date 2020/05/16
     **/
    @ApiOperation("角色菜单关联新增")
    @RequestMapping("/save")
    @ResponseBody
    public CommonResult<Integer> save(@RequestBody SysRolesMenus sysRolesMenus) {
        int count = sysRolesMenusService.insert(sysRolesMenus);
        return CommonResult.success(count);
    }

    /**
     * 批量新增
     *
     * @author water-platform
     * @date 2020/05/16
     **/
    @ApiOperation("角色菜单关联新增")
    @RequestMapping("/saveList")
    @ResponseBody
    public CommonResult<Integer> saveList(@RequestBody List<SysRolesMenus> sysRolesMenus,
                                          @RequestParam(required = false) String roleId) {
        int count = sysRolesMenusService.insertList(sysRolesMenus, roleId);
        return CommonResult.success(count);
    }

    /**
     * 刪除
     *
     * @author water-platform
     * @date 2020/05/16
     **/
    @ApiOperation("角色菜单关联删除")
    @RequestMapping("/delete/{roleId}")
    @ResponseBody
    public CommonResult<Integer> delete(@PathVariable String roleId) {
        int count = sysRolesMenusService.delete(roleId);
        return CommonResult.success(count);
    }
}
