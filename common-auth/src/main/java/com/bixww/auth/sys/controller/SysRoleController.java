package com.bixww.auth.sys.controller;

import com.bixww.auth.sys.dto.SysRoleDto;
import com.bixww.auth.sys.model.SysRole;
import com.bixww.auth.sys.query.SysRoleQuery;
import com.bixww.auth.sys.service.SysRoleService;
import com.bixww.auth.sys.service.SysRolesMenusService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * @author water-platform
 * @description 角色表Controller
 * @date 2020-04-21 15:41:29
 */
@Controller
@Api(tags = "sysRole", description = "角色表")
@RequestMapping(value = "/sysRole")
public class SysRoleController {

    @Autowired
    private SysRoleService sysRoleService;
    @Autowired
    private SysRolesMenusService sysRolesMenusService;

    @ApiOperation("角色表分页查询")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SysRole>> list(SysRoleQuery query) {
        List<SysRole> list = sysRoleService.list(query);
        return CommonResult.success(list);
    }
    /**
     * 新增
     *
     * @author water-platform
     * @date 2020/04/21
     **/
    @ApiOperation("角色表新增")
    @RequestMapping(value = "/save",method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> save(@RequestBody SysRoleDto sysRoleDTO) {
        int count = sysRoleService.insert(sysRoleDTO);
        return CommonResult.success(count);
    }

    /**
     * 刪除
     *
     * @author water-platform
     * @date 2020/04/21
     **/
    @ApiOperation("角色表删除")
    @RequestMapping("/delete")
    @ResponseBody
    public CommonResult<Integer> delete(@RequestBody SysRoleQuery query) {
        if ("1".equals(query.getId()) || "role_admin".equals(query.getId())) {
            return CommonResult.failed(403, "该角色无法被删除!");
        }
        int count = sysRoleService.delete(query);
        return CommonResult.success(count);
    }

    /**
     * 删除多项
     */
    @PostMapping("/deleteMultiple")
    @ApiOperation(value = "批量删除")
    @ResponseBody
    public CommonResult<Integer> deleteMultiple(@RequestBody ArrayList<String> roleList){
        for (String roleId : roleList) {
            if ("1".equals(roleId) || "role_admin".equals(roleId)) {
                return CommonResult.failed(403, "该角色无法被删除!");
            }
        }
        try {
            return CommonResult.success(sysRoleService.deleteMultiple(roleList));
        } catch (Exception e) {
            return CommonResult.failed();
        }
    }

    /**
     * 更新
     *
     * @author water-platform
     * @date 2020/04/21
     **/
    @ApiOperation("角色表修改")
    @RequestMapping("/update")
    @ResponseBody
    public CommonResult<Integer> update(@RequestBody SysRoleDto sysRoleDTO) {
        int count = sysRoleService.update(sysRoleDTO);
        return CommonResult.success(count);
    }
}
