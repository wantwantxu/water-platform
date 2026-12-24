package com.bixww.forecast.objects.controller;

import com.bixww.forecast.objects.model.SsFcstPlanResults;
import com.bixww.forecast.objects.query.FcstPlanResultsQuery;
import com.bixww.forecast.objects.service.SsFcstPlanResultsService;
import com.bixww.common.vo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
@Tag(name = "预报方案结果", description = "预报方案结果")
@RequestMapping(value = "/forecast/planResults")
public class FcstPlanResultsController {
    @Autowired
    private SsFcstPlanResultsService ssFcstPlanResultsService;

    @Operation(summary ="流域查询")
    @GetMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<SsFcstPlanResults>> list(FcstPlanResultsQuery query) {
        List<SsFcstPlanResults> list = ssFcstPlanResultsService.list(query);
        return CommonResult.success(list);
    }
}
