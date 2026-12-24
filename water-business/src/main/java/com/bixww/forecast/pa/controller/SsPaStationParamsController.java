package com.bixww.forecast.pa.controller;
import com.bixww.forecast.pa.model.SsPaStationParams;
import com.bixww.forecast.pa.service.SsPaStationParamsService;
import com.bixww.common.vo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Tag(name = "测站信息")
@RestController
@RequestMapping(value = "/forecast/pa/stationParams")
public class SsPaStationParamsController {

    @Autowired
    private SsPaStationParamsService service;


    /**
     * 测站最大值修改
     * @param ssPaStationParams
     * @return
     */

    @PostMapping(value = "/updateById")
    @Operation(
            summary = "测站最大值修改",
            description = "传入测站类参数修改"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "修改成功！")
    })
    @ResponseBody
    public CommonResult<Integer> update(@RequestBody SsPaStationParams ssPaStationParams){
        Integer integer = service.update(ssPaStationParams);
        return CommonResult.success(integer);
    }

}
