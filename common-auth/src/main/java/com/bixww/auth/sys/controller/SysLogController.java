package com.bixww.auth.sys.controller;

import com.bixww.auth.sys.dto.SysLogDto;
import com.bixww.auth.sys.model.SysLog;
import com.bixww.auth.sys.query.SysLogQuery;
import com.bixww.auth.sys.service.SysLogService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @description sys_logController
 * @author water-platform
 * @date 2020-10-28 23:57:31
 */
@Controller
@Api(tags = "sysLog", description = "sys_log")
@RequestMapping(value = "/sysLog")
public class SysLogController {

    @Autowired
    private SysLogService sysLogService;

    @ApiOperation("sys_log分页查询")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SysLog>> list(SysLogQuery queryParam) {
        List<SysLog> list = sysLogService.list(queryParam);
        return CommonResult.success(list);
    }

    /**
     * 新增
     * @author water-platform
     * @date 2020/10/28
     **/
    @ApiOperation("sys_log新增")
    @RequestMapping("/save")
    @ResponseBody
    public CommonResult<Integer> save(@RequestBody SysLogDto sysLogDTO){
        int count = sysLogService.insert(sysLogDTO);
        return CommonResult.success(count);
    }

    /**
     * 刪除
     * @author water-platform
     * @date 2020/10/28
     **/
    @ApiOperation("sys_log删除")
    @RequestMapping("/delete")
    @ResponseBody
    public CommonResult<Integer> delete(@RequestBody SysLogQuery query){
        int count = sysLogService.delete(query);
        return CommonResult.success(count);
    }

    /**
     * 更新
     * @author water-platform
     * @date 2020/10/28
     **/
    @ApiOperation("sys_log修改")
    @RequestMapping("/update")
    @ResponseBody
    public CommonResult<Integer> update(@RequestBody SysLogDto sysLogDTO){
        int count = sysLogService.update(sysLogDTO);
        return CommonResult.success(count);
    }
}
