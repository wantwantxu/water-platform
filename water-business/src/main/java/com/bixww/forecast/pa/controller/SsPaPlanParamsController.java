package com.bixww.forecast.pa.controller;

import com.bixww.forecast.pa.model.SsPaPlanParams;
import com.bixww.forecast.pa.query.SsPaPlanParamsQuery;
import com.bixww.forecast.pa.service.SsPaPlanService;
import com.bixww.forecast.pa.service.SsPaPlanParamsService;
import com.bixww.common.vo.CommonResult;
import com.bixww.xcommon.vo.IPage;
import com.bixww.xcommon.vo.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Tag(name = "测站管理接口,k值管理接口")
@RestController
@RequestMapping(value = "/forecast/pa/planParams")
public class SsPaPlanParamsController {

    @Autowired
    private SsPaPlanParamsService service;

    @Autowired
    private SsPaPlanService ssPaPlanService;


    /**
     * 测站管理列表
     *
     * @return
     */
    @Operation(
            summary = "查询测站,k值",
            description = "可传参数:current(页数),bsnmId(流域id),projectId(方案id),areaId(分区id),stcd(测站编码),stnm(测站名称)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功！")
    })
    @GetMapping(value = "/list")
    @ResponseBody
    public CommonResult<IPage<SsPaPlanParams>> list(Page<SsPaPlanParams> page, SsPaPlanParamsQuery query) {
        IPage<SsPaPlanParams> list = service.list(page, query);
        return CommonResult.success(list);
    }


    /**
     * 修改
     *
     * @param ssPaPlanParams
     * @return
     */

    @PostMapping(value = "/updateById")
    @Operation(
            summary = "测站修改",
            description = "传入测站实体类信息修改"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "修改成功！")
    })
    @ResponseBody
    public CommonResult<Integer> update(@RequestBody SsPaPlanParams ssPaPlanParams) {
        Integer integer = null;
        try {
            integer = service.update(ssPaPlanParams);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return CommonResult.success(integer);
    }


    /**
     * 添加
     *
     * @param list
     * @return
     */
    @PostMapping(value = "/insert")
    @Operation(
            summary = "测站添加",
            description = "传入测站实体类集合添加"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "添加成功！")
    })
    @ResponseBody
    public CommonResult<Integer> insert(@RequestBody List<SsPaPlanParams> list) {
        Integer row = service.insert(list);
        return CommonResult.success(row);

    }

    /**
     * 单个删除
     *
     * @param ssPaPlanParams
     * @return
     */
    @PostMapping(value = "/delete")
    @Operation(
            summary = "测站删除",
            description = "传入测站id删除"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "删除成功！")
    })
    @ResponseBody
    private CommonResult<Integer> delete(@RequestBody SsPaPlanParams ssPaPlanParams) {
        int count = service.delete(ssPaPlanParams);
        return CommonResult.success(count);
    }
}
