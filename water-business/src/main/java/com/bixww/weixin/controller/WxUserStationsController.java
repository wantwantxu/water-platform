package com.bixww.weixin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bixww.weixin.dto.WxUserStationsDto;
import com.bixww.weixin.model.WxUserStations;
import com.bixww.weixin.query.WxUserStationsQuery;
import com.bixww.weixin.service.WxUserStationsService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "用户站点订阅管理", description = "管理员对用户订阅站点的增删改查及审批")
@RestController
@RequestMapping(value = "/wxadmin/userStations")
public class WxUserStationsController {

    @Autowired
    private WxUserStationsService wxUserStationsService;

    @ApiOperation("查询用户订阅列表（分页）")
    @GetMapping("/list")
    public CommonResult<Page<WxUserStations>> list(WxUserStationsQuery query) {
        Page<WxUserStations> list = wxUserStationsService.listPage(query);
        return CommonResult.success(list);
    }

    @ApiOperation("查询未订阅站点（可添加）")
    @GetMapping("/listAvailable")
    public CommonResult<List<WxUserStationsDto>> listAvailable(WxUserStationsQuery query) {
        return CommonResult.success(wxUserStationsService.listAvailable(query));
    }

    @ApiOperation("为用户添加订阅")
    @PostMapping("/save")
    public CommonResult<Integer> save(@RequestBody WxUserStationsQuery query) {
        int count = wxUserStationsService.insert(query.getUserId(), query.getStcdList());
        return CommonResult.success(count);
    }

    @ApiOperation("删除用户订阅")
    @PostMapping("/delete")
    public CommonResult<Integer> delete(@RequestBody WxUserStationsQuery query) {
        int count = wxUserStationsService.delete(query.getUserId(), query.getStcdList());
        return CommonResult.success(count);
    }

    @ApiOperation("审批通过")
    @PostMapping("/approve")
    public CommonResult<Integer> approve(@RequestBody WxUserStationsQuery query) {
        int count = wxUserStationsService.approve(query.getStcdList());
        return CommonResult.success(count);
    }

    @ApiOperation("批量审批通过")
    @PostMapping("/batchApprove")
    public CommonResult<Integer> batchApprove(@RequestBody WxUserStationsQuery query) {
        int count = wxUserStationsService.batchApprove(query.getStcdList());
        return CommonResult.success(count);
    }
}
