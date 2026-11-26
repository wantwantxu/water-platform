package com.bixww.sl.controller;

import com.bixww.sl.dto.*;
import com.bixww.sl.query.StSoilRQuery;
import com.bixww.sl.service.StSoilRService;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * @description 土壤墒情表Controller
 * @author water-platform
 * @date
 */
@Controller
@Api(tags = "stPptnR", description = "土壤墒情表")
@RequestMapping(value = "/sl/stSoilR")
public class StSoilRController {

    @Autowired
    private StSoilRService stSoilRService;

    @ApiOperation("各站点最新降雨数据")
    @RequestMapping(value = "/listNew")
    @ResponseBody
    public CommonResult<List<StSoilRDto>> listNew(StSoilRQuery query) {
        List<StSoilRDto> list = stSoilRService.listNew(query);
        return CommonResult.success(list);
    }

    @ApiOperation("墒情表分页查询")
    @RequestMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<StSoilRDto>> list(StSoilRQuery query) {
        List<StSoilRDto> list = stSoilRService.list(query);
        return CommonResult.success(list);
    }
}
