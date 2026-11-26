package com.bixww.duty.controller;


import com.bixww.duty.model.SsTelemetryStation;
import com.bixww.duty.service.SsTelemetryStationService;
import com.bixww.xcommon.vo.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/ss/duty/telemetryStation")
public class SsTelemetryStationController {

    @Autowired
    private SsTelemetryStationService service;


    @GetMapping("/search")
    public CommonResult<List<SsTelemetryStation>> search(@RequestParam(name = "keyword") String keyword) {
        return CommonResult.success(service.search(keyword));
    }

}
