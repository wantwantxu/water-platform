package com.bixww.auth.sys.controller;

import com.bixww.auth.sys.dto.SysDeptDto;
import com.bixww.auth.sys.query.SysDeptQuery;
import com.bixww.auth.sys.service.SysDeptService;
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
 * @description 部门Controller
 * @date 2020-04-20 11:49:08
 */
@Controller
@Api(tags = "sysDept", description = "部门")
@RequestMapping(value = "/sysDept")
public class SysDeptController {

    @Autowired
    private SysDeptService sysDeptService;

    @ApiOperation("部门分页查询")
    @RequestMapping(value = "/tree", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SysDeptDto>> tree(SysDeptQuery query) {
        List<SysDeptDto> list = sysDeptService.list(query);
        try {
            return CommonResult.success(TreeUtils.ListToTree(list));
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        return CommonResult.success();
    }


    @ApiOperation("部门分页查询")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SysDeptDto>> list(SysDeptQuery query) {
        List<SysDeptDto> list = sysDeptService.list(query);
        return CommonResult.success(list);
    }

    /**
     * 新增
     *
     * @author water-platform
     * @date 2020/04/20
     **/
    @ApiOperation("部门新增")
    @RequestMapping(value = "/save", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> save(@RequestBody SysDeptDto sysDeptDTO) {
        int count = sysDeptService.insertSysDept(sysDeptDTO);
        return CommonResult.success(count);
    }
    /**
     * 刪除
     *
     * @author water-platform
     * @date 2020/04/20
     **/
    @ApiOperation("部门删除")
    @RequestMapping("/delete")
    @ResponseBody
    public CommonResult<Integer> delete(@RequestBody SysDeptQuery query) {
        int count = sysDeptService.delete(query);
        return CommonResult.success(count);
    }

    /**
     * 删除多项
     */
    @PostMapping("/deleteMultiple")
    @ApiOperation(value = "批量删除")
    @ResponseBody
    public CommonResult<Integer> deleteMultiple(@RequestBody ArrayList<String> deptList){
        try {
            return CommonResult.success(sysDeptService.deleteMultiple(deptList));
        } catch (Exception e) {
            return CommonResult.failed();
        }
    }

    /**
     * 更新
     *
     * @author water-platform
     * @date 2020/04/20
     **/
    @ApiOperation("部门修改")
    @RequestMapping("/update")
    @ResponseBody
    public CommonResult<Integer> update(@RequestBody SysDeptDto sysDeptDTO) {
        int count = sysDeptService.update(sysDeptDTO);
        return CommonResult.success(count);
    }
}
