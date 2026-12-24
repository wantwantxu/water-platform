package com.bixww.forecast.objects.controller;

import com.bixww.forecast.objects.dto.FcstPlanRelStationDto;
import com.bixww.forecast.objects.dto.PlanRelModelAndStationRequest;
import com.bixww.forecast.objects.model.SsFcstPlan;
import com.bixww.forecast.objects.service.SsFcstPlanService;
import com.bixww.common.vo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@Tag(name = "方案信息", description = "方案信息")
@RequestMapping(value = "/forecast/plan")
public class FcstPlanController {
    @Autowired
    private SsFcstPlanService ssFcstPlanService;

    @Operation(summary ="方案查询")
    @GetMapping(value = "/listByModelId")
    @ResponseBody
    public CommonResult<List<SsFcstPlan>> listByModelId(@RequestParam(required = false) Integer modelId) {
        List<SsFcstPlan> list = ssFcstPlanService.listByModelId(modelId);
        return CommonResult.success(list);
    }

    @Operation(summary ="方案查询")
    @GetMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<SsFcstPlan>> list(@RequestParam(required = false) String objectsId, @RequestParam(required = false) Integer modelId) {
        List<SsFcstPlan> list = ssFcstPlanService.list(objectsId, modelId);
        return CommonResult.success(list);
    }

    @Operation(summary ="新增方案")
    @PostMapping(value = "/save")
    @ResponseBody
    public CommonResult<Integer> save(@RequestBody SsFcstPlan ssFcstPlan) {
        return CommonResult.success(ssFcstPlanService.save(ssFcstPlan));
    }

    @Operation(summary ="新增方案")
    @PostMapping(value = "/saveAndRelStation")
    @ResponseBody
    public CommonResult<Integer> saveAndRelStation(@RequestBody FcstPlanRelStationDto fcstPlanRelStationDto) {
        return CommonResult.success(ssFcstPlanService.save(fcstPlanRelStationDto));
    }

    @Operation(summary ="删除")
    @PostMapping(value = "/remove/{id}")
    @ResponseBody
    public CommonResult<Integer> remove(@PathVariable("id") Integer id) {
        int result = ssFcstPlanService.remove(id);
        return CommonResult.success(result);
    }

    @Operation(summary ="更新方案关联的模型参数和站点")
    @PostMapping(value = "/updateRelModelAndStation")
    @ResponseBody
    public CommonResult<Integer> updateRelModelAndStation(@RequestBody PlanRelModelAndStationRequest request) {
        int result= ssFcstPlanService.updateRelModelAndStation(request);
        return CommonResult.success(result);
    }
}
