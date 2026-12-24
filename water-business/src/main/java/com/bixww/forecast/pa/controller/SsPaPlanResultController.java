package com.bixww.forecast.pa.controller;

import com.bixww.forecast.pa.model.SsPaPlanResult;
import com.bixww.forecast.pa.query.SsPaPlanResultQuery;
import com.bixww.forecast.pa.service.SsPaPlanResultService;
import com.bixww.common.vo.CommonResult;
import com.bixww.xcommon.vo.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@Slf4j
@Tag(name = "方案结果查询", description = "查询方案运行结果数据")
@RestController
@RequestMapping(value = "/forecast/pa/planResult")
public class SsPaPlanResultController {

    @Autowired
    private SsPaPlanResultService ssPaPlanResultService;

    @Operation(summary = "分页查询方案结果")
    @PostMapping("/list")
    public CommonResult<Page<SsPaPlanResult>> list(@RequestBody SsPaPlanResultQuery query) {
        return CommonResult.success(ssPaPlanResultService.listPage(query)
        );
    }
}
