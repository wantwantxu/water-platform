package com.bixww.auth.sys.controller;

import com.bixww.auth.sys.dto.SysMenuDto;
import com.bixww.auth.sys.query.SysMenuQuery;
import com.bixww.auth.sys.service.SysMenuService;
import com.bixww.xcommon.util.TreeUtils;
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
 * @description 系统菜单Controller
 * @date 2020-04-21 15:40:52
 */
@Controller
@Api(tags = "sysMenu", description = "系统菜单")
@RequestMapping(value = "/sysMenu")
public class SysMenuController {

    @Autowired
    private SysMenuService sysMenuService;

    @ApiOperation("系统菜单分页查询")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SysMenuDto>> list(SysMenuQuery query) {
        List<SysMenuDto> list = sysMenuService.list(query);
        return CommonResult.success(list);
    }

    @ApiOperation("系统菜单分页查询")
    @RequestMapping(value = "/treeList", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SysMenuDto>> tree(SysMenuQuery query) {
        List<SysMenuDto> list = sysMenuService.list(query);
        try {
            return CommonResult.success(TreeUtils.ListToTree(list));
        } catch (IllegalAccessException e) {
            e.printStackTrace();
            return CommonResult.failed("菜单树构建失败: " + e.getMessage());
        }
    }

    /**
     * 新增
     *
     * @author water-platform
     * @date 2020/04/21
     **/
    @ApiOperation("系统菜单新增")
    @RequestMapping(value = "/save", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> save(@RequestBody SysMenuDto sysMenuDTO) {
        int count = sysMenuService.insert(sysMenuDTO);
        return CommonResult.success(count);
    }

    /**
     * 刪除
     *
     * @author water-platform
     * @date 2020/04/21
     **/
    @ApiOperation("系统菜单删除")
    @RequestMapping(value = "/delete",method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> delete(@RequestBody SysMenuQuery query) {
        int count = sysMenuService.delete(query);
        return CommonResult.success(count);
    }

    /**
     * 删除多项
     */
    @PostMapping("/deleteMultiple")
    @ApiOperation(value = "批量删除")
    @ResponseBody
    public CommonResult<Integer> deleteMultiple(@RequestBody ArrayList<String> menuList){
        try {
            return CommonResult.success(sysMenuService.deleteMultiple(menuList));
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
    @ApiOperation("系统菜单修改")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> update(@RequestBody SysMenuDto sysMenuDTO) {
        int count = sysMenuService.update(sysMenuDTO);
        return CommonResult.success(count);
    }
}
