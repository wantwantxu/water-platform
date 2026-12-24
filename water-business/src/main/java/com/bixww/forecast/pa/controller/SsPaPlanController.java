package com.bixww.forecast.pa.controller;

import com.bixww.forecast.pa.model.SsPaPlan;
import com.bixww.forecast.pa.query.SsPaPlanQuery;
import com.bixww.forecast.pa.service.SsPaPlanService;
import com.bixww.common.vo.CommonResult;
import com.bixww.xcommon.vo.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@Slf4j
@Tag(name = "方案管理接口")
@RestController
@RequestMapping(value = "/forecast/pa/plan")
public class SsPaPlanController {

    @Autowired
    private SsPaPlanService service;


    /**
     * PA方案列表
     * @return
     */
//    @Operation(summary ="查询方案", notes="可传参数projectId(方案id),bsnmId(流域id)")
//    @ApiResponses({
//            @ApiResponse(code = 200, message = "查询成功！")})
//
//    @GetMapping(value = "/list")
//    @ResponseBody
//    public CommonResult<List<SsPaProjectManageDto>> listNew(SsPaQuery query) {
//        List<SsPaProjectManage> list = service.list(query);
//        List<SsPaProjectManageDto> listDto= SsPaProjectManageConver.INSTANCE.convertDTO(list);;
//        int order=0;
//        for( SsPaProjectManageDto ssPaProjectManageDto:listDto){
//            order++;
//            ssPaProjectManageDto.setOrder(order);
//        }
//        return CommonResult.success(listDto);
//    }

    /**
     * PA方案列表
     *
     * @return
     */
    @Operation(
            summary = "查询方案",
            description = "可传参数:current(页数),projectId(方案id),bsnmId(流域id)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功！")
    })
    @GetMapping(value = "/list")
    @ResponseBody
    public CommonResult<Page<SsPaPlan>> list(Page<SsPaPlan> page, SsPaPlanQuery query) {
        Page<SsPaPlan> list = service.list(page, query);
        return CommonResult.success(list);
    }


    /**
     * PA方案修改
     *
     * @param ssPaPlan
     * @return
     */

    @PostMapping(value = "/updateById")
    @Operation(
            summary = "方案修改",
            description = "传入方案实体类参数修改"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "修改成功！")
    })
    @ResponseBody
    public CommonResult<Integer> update(@RequestBody SsPaPlan ssPaPlan) {
        Integer integer = service.update(ssPaPlan);
        if (integer == 500) {
            return CommonResult.failed("方案名称重复");
        }
        return CommonResult.success(integer);
    }


    /**
     * 添加
     *
     * @param ssPaPlan
     * @return
     */
    @PostMapping(value = "/insert")
    @Operation(
            summary = "方案添加",
            description = "传入方案实体类参数"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "添加成功！")
    })
    @ResponseBody
    public CommonResult<Integer> insert(@RequestBody SsPaPlan ssPaPlan) {
        Integer row = service.insert(ssPaPlan);
        return CommonResult.success(row);

    }


    /**
     * 单个删除
     *
     * @param ssPaPlan
     * @return
     */
    @PostMapping(value = "/delete")
    @Operation(
            summary = "方案删除",
            description = "传入方案id删除"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "修改成功！")
    })
    @ResponseBody
    private CommonResult<Integer> delete(@RequestBody SsPaPlan ssPaPlan) {
        int count = service.delete(ssPaPlan);
        return CommonResult.success(count);
    }
}
