package com.bixww.stats.controller;

import com.bixww.stats.service.StationCounterService;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;

/**
 * @author water-platform
 * @description 统计水文站点Controller
 */
@Controller
@Api(tags = "stationCounter", description = "统计水文站点")
@RequestMapping(value = "/stats/stationCounter")
public class StationCounterController {
    @Autowired
    private StationCounterService service;


    @ApiOperation("所有水文站点数量")
    @RequestMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<Map<String, Object>>> list() {
        return CommonResult.success(service.list());
    }

}
