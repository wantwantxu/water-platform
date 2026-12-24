package com.bixww.forecast.objects.controller;

import com.bixww.forecast.objects.model.SsFcstPlanParams;
import com.bixww.forecast.objects.service.SsFcstPlanParamsService;
import com.bixww.common.vo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@Tag(name = "方案参数", description = "方案参数")
@RequestMapping(value = "/forecast/planParams")
public class FcstPlanParamsController {
    @Autowired
    private SsFcstPlanParamsService ssFcstPlanParamsService;

    @Operation(summary ="流域查询")
    @GetMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<SsFcstPlanParams>> list(@RequestParam(required = false) Integer planId, @RequestParam(required = false) Integer modelId) {
        List<SsFcstPlanParams> list = ssFcstPlanParamsService.list(planId, modelId);
        return CommonResult.success(list);
    }

    @Operation(summary ="保存")
    @PostMapping(value = "/save")
    @ResponseBody
    public CommonResult<Integer> saveParam(@RequestBody SsFcstPlanParams ssFcstPlanParams) {
        try {
            return CommonResult.success(ssFcstPlanParamsService.save(ssFcstPlanParams));
        }catch (Exception ex) {
            return CommonResult.failed(ex.getMessage());
        }
    }

    @Operation(summary ="修改")
    @PostMapping(value = "/update")
    @ResponseBody
    public CommonResult<Integer> updateParam(@RequestBody SsFcstPlanParams ssFcstPlanParams) {
        try {
            return CommonResult.success(ssFcstPlanParamsService.update(ssFcstPlanParams));
        } catch (Exception ex) {
            return CommonResult.failed(ex.getMessage());
        }
    }

    @Operation(summary ="删除")
    @PostMapping(value = "/remove/{id}")
    @ResponseBody
    public CommonResult<Integer> remove(@PathVariable("id") Integer id) {
        try {
            return CommonResult.success(ssFcstPlanParamsService.remove(id));
        } catch (Exception ex) {
            return CommonResult.failed(ex.getMessage());
        }
    }
}
