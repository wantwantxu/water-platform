package com.bixww.forecast.pa.controller;

import com.bixww.forecast.pa.model.SsPaPartition;
import com.bixww.forecast.pa.service.SsPaPartitionService;
import com.bixww.common.vo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Tag(name = "分区接口")
@RestController
@RequestMapping(value = "/forecast/pa/partition")
public class SsPaPartitionController {

    @Autowired
    private SsPaPartitionService service;


    /**
     * PA方案列表
     * @return
     */
    @Operation(
            summary = "查询分区",
            description = "可传参数: projectId(方案id), bsnmId(流域id)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功！")
    })
    @GetMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<SsPaPartition>> list(Integer planId) {
        List<SsPaPartition> list = service.listByPlanId(planId);
        return CommonResult.success(list);
    }


    /**
     * 添加
     * @param ssPaPartition
     * @return
     */
    @PostMapping(value = "/insert")
    @Operation(
            summary = "分区添加",
            description = "传入测站实体类信息添加"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "添加成功！")
    })
    @ResponseBody
    public CommonResult<Integer> insert(@RequestBody SsPaPartition ssPaPartition){
        Integer integer = service.insert(ssPaPartition);
        return CommonResult.success(integer);

    }

    /**
     * 分区修改
     * @param ssPaPartition
     * @return
     */

    @PostMapping(value = "/updateById")
    @Operation(
            summary = "分区修改",
            description = "传入分区体类参数修改"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "修改成功！")
    })
    @ResponseBody
    public CommonResult<Integer> update(@RequestBody SsPaPartition ssPaPartition){
        Integer integer = service.update(ssPaPartition);
        return CommonResult.success(integer);
    }



    /**
     * 单个删除
     * @param ssPaPartition
     * @return
     */
    @PostMapping(value = "/delete")
    @Operation(
            summary = "分区删除",
            description = "传入分区id删除"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "删除成功！")
    })
    @ResponseBody
    private CommonResult<Integer> delete(@RequestBody SsPaPartition ssPaPartition){
        int count = service.delete(ssPaPartition);
        return CommonResult.success(count);
    }



}
