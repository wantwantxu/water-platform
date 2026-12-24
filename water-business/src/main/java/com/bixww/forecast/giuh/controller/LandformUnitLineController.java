package com.bixww.forecast.giuh.controller;

import com.bixww.forecast.giuh.dto.IUHFlowPoint;
import com.bixww.forecast.giuh.query.LandformRunoffQuery;
import com.bixww.forecast.giuh.service.LandformUnitLineService;
import com.bixww.common.vo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
@Tag(name = "地貌单位线预报", description = "地貌单位线预报")
@RequestMapping(value = "/forecast/landformUnitLine")
public class LandformUnitLineController {
    @Autowired
    private LandformUnitLineService landformUnitLineService;

    @Operation(summary ="得到结果")
    @PostMapping(value = "/getResult")
    @ResponseBody
    public CommonResult<List<IUHFlowPoint>> getResult(@RequestBody LandformRunoffQuery query) {
        List<IUHFlowPoint> list = landformUnitLineService.listRunoff(query);
        return CommonResult.success(list);
    }
}
