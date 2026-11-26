package com.bixww.sl.controller;

import com.bixww.sl.model.StRsvrfsrB;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.sl.service.StRsvrfsrBService;
import com.bixww.xcommon.vo.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
@RestController
@RequestMapping("/sl/stRsvrfsrB")
public class StRsvrfsrBController {

    @Autowired
    private StRsvrfsrBService stRsvrfsrBService;

    @RequestMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<StRsvrfsrB>> list(StationTimeSeriesQuery query) {
        List<StRsvrfsrB> list = stRsvrfsrBService.list(query);
        return CommonResult.success(list);
    }


}
