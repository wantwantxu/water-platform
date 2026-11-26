package com.bixww.ss.controller;

import com.bixww.ss.model.SsRegion;
import com.bixww.ss.query.SsRegionQuery;
import com.bixww.ss.service.impl.SsRegionServiceImpl;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Slf4j
@Controller
@RequestMapping(value = "/ss/region")
public class SsRegionController {


    @Autowired
    private SsRegionServiceImpl service;

    @ApiOperation("查询")
    @RequestMapping(value = "/list")
    @ResponseBody
    private CommonResult<List<SsRegion>> list(SsRegionQuery query) {

        List<SsRegion>  list=service.list(query);
        return CommonResult.success(list);
    }

}
