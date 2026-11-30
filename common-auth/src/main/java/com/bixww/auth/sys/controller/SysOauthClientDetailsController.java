package com.bixww.auth.sys.controller;

import com.bixww.auth.sys.dto.SysOauthClientDetailsDto;
import com.bixww.auth.sys.query.SysOauthClientDetailsQuery;
import com.bixww.auth.sys.service.SysOauthClientDetailsService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * OAuth2 客户端管理（表 ss_sys_oauth_client_details）。
 */
@Controller
@Api(tags = "sysOauthClientDetails", description = "单点登录客户端")
@RequestMapping(value = "/sysOauthClientDetails")
public class SysOauthClientDetailsController {

    @Autowired
    private SysOauthClientDetailsService sysOauthClientDetailsService;

    @ApiOperation("客户端列表")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SysOauthClientDetailsDto>> list(SysOauthClientDetailsQuery query) {
        List<SysOauthClientDetailsDto> list = sysOauthClientDetailsService.list(query);
        return CommonResult.success(list);
    }

    @ApiOperation("按 clientId 查询")
    @RequestMapping(value = "/{clientId}", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<SysOauthClientDetailsDto> get(@PathVariable String clientId) {
        SysOauthClientDetailsDto dto = sysOauthClientDetailsService.getByClientId(clientId);
        if (dto == null) {
            return CommonResult.failed("客户端不存在");
        }
        return CommonResult.success(dto);
    }

    @ApiOperation("新增客户端")
    @RequestMapping(value = "/save", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> save(@RequestBody SysOauthClientDetailsDto dto) {
        int count = sysOauthClientDetailsService.save(dto);
        if (count == 0) {
            return CommonResult.failed("新增失败，clientId 可能已存在");
        }
        return CommonResult.success(count);
    }

    @ApiOperation("更新客户端")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> update(@RequestBody SysOauthClientDetailsDto dto) {
        int count = sysOauthClientDetailsService.update(dto);
        if (count == 0) {
            return CommonResult.failed("更新失败");
        }
        return CommonResult.success(count);
    }

    @ApiOperation("删除客户端")
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> delete(@RequestBody SysOauthClientDetailsQuery query) {
        String clientId = query.getClientId() != null ? query.getClientId() : query.getId();
        int count = sysOauthClientDetailsService.delete(clientId);
        return CommonResult.success(count);
    }

    @ApiOperation("批量删除客户端")
    @RequestMapping(value = "/deleteMultiple", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> deleteMultiple(@RequestBody ArrayList<String> clientIds) {
        int count = sysOauthClientDetailsService.deleteMultiple(clientIds);
        return CommonResult.success(count);
    }
}
