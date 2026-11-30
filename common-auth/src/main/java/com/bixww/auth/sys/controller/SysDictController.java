package com.bixww.auth.sys.controller;

import com.bixww.auth.sys.dto.SysDictDto;
import com.bixww.auth.sys.model.SysDict;
import com.bixww.auth.sys.query.SysDictQuery;
import com.bixww.auth.sys.service.SysDictService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author water-platform
 * @description 系统字典表Controller
 * @date 2020-04-23 11:56:41
 */
@Controller
@Api(tags = "sysDict", description = "系统字典表")
@RequestMapping(value = "/sysDict")
public class SysDictController {

    @Autowired
    private SysDictService sysDictService;

    @RequestMapping(value = "/listDict",method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<Map<String, List<SysDict>>> listDict(SysDictQuery query){
        return CommonResult.success(sysDictService.getDictMap(query));
    }

    @ApiOperation("系统字典表分页查询")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SysDict>> list(SysDictQuery query) {
        List<SysDict> list = sysDictService.list(query);
        return CommonResult.success(list);
    }

    /**
     * 新增
     *
     * @author water-platform
     * @date 2020/04/23
     **/
    @CrossOrigin
    @ApiOperation("系统字典表新增")
    @RequestMapping("/save")
    @ResponseBody
    public CommonResult<Integer> save(@RequestBody SysDictDto sysDictDTO) {
        int count = sysDictService.insert(sysDictDTO);
        return CommonResult.success(count);
    }
    /**
     * 刪除
     *
     * @author water-platform
     * @date 2020/04/23
     **/
    @ApiOperation("系统字典表删除")
    @RequestMapping("/delete")
    @ResponseBody
    public CommonResult<Integer> delete(@RequestBody  SysDictQuery query) {
        int count = sysDictService.delete(query);
        return CommonResult.success(count);
    }

    /**
     * 删除多项
     */
    @PostMapping("/deleteMultiple")
    @ApiOperation(value = "批量删除")
    @ResponseBody
    public CommonResult<Integer> deleteMultiple(@RequestBody ArrayList<String> dictList){
        try {
            return CommonResult.success(sysDictService.deleteMultiple(dictList));
        } catch (Exception e) {
            return CommonResult.failed();
        }
    }

    /**
     * 更新
     *
     * @author water-platform
     * @date 2020/04/23
     **/
    @ApiOperation("系统字典表修改")
    @RequestMapping("/update")
    @ResponseBody
    public CommonResult<Integer> update(@RequestBody SysDictDto sysDictDTO) {
        int count = sysDictService.update(sysDictDTO);
        return CommonResult.success(count);
    }
}
