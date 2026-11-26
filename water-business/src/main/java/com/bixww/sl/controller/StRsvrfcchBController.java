package com.bixww.sl.controller;


import com.bixww.sl.dto.StRsvrfcchBDto;
import com.bixww.sl.model.StRsvrfcchB;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.sl.service.StRsvrfcchBService;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * (StRsvrfcchB)表控制层
 *
 * @author makejava
 * @since 2022-12-27 19:25:59
 */
@RestController
@RequestMapping("/sl/stRsvrfcchB")
public class StRsvrfcchBController {
    /**
     * 服务对象
     */
    @Resource
    private StRsvrfcchBService stRsvrfcchBService;

    /**
     * 查询所有数据
     * @param stationQuery 查询实体
     * @return 所有数据
     */
    @ApiOperation("查询")
    @RequestMapping(value = "/list")
    public CommonResult<List<StRsvrfcchB>> list(StationTimeSeriesQuery stationQuery) {
        List<StRsvrfcchB> list = stRsvrfcchBService.list(stationQuery);
        return CommonResult.success(list);
    }

    @ApiOperation("查询水库类型（中，小，大）")
    @RequestMapping(value = "/listType")
    public CommonResult<List<StRsvrfcchBDto>> listType() {
        List<StRsvrfcchBDto> list = stRsvrfcchBService.listType();
        return CommonResult.success(list);
    }


}

