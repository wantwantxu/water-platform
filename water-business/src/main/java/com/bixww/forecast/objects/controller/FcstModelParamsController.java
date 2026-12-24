package com.bixww.forecast.objects.controller;

import com.bixww.forecast.objects.model.SsFcstModelParams;
import com.bixww.forecast.objects.service.SsFcstModelParamsService;
import com.bixww.common.vo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
@Tag(name = "模型参数", description = "模型参数")
@RequestMapping(value = "/forecast/model/params")
public class FcstModelParamsController {
    @Autowired
    private SsFcstModelParamsService ssFcstModelParamsService;

    @Operation(summary ="列表")
    @GetMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<SsFcstModelParams>> list(@RequestParam Integer modelId) {
        List<SsFcstModelParams> list = ssFcstModelParamsService.list(modelId);
        return CommonResult.success(list);
    }

    @Operation(summary ="新增")
    @PostMapping(value = "/save")
    @ResponseBody
    public CommonResult<Integer> save(@RequestBody SsFcstModelParams ssFcstModelParams) {
        try {
            return CommonResult.success(ssFcstModelParamsService.save(ssFcstModelParams));
        } catch (Exception ex) {
            return CommonResult.failed(ex.getMessage());
        }
    }

    @Operation(summary ="修改")
    @PostMapping(value = "/update")
    @ResponseBody
    public CommonResult<Integer> update(@RequestBody SsFcstModelParams ssFcstModelParams) {
        try {
            return CommonResult.success(ssFcstModelParamsService.update(ssFcstModelParams));
        } catch (Exception ex) {
            return CommonResult.failed(ex.getMessage());
        }
    }

    @Operation(summary ="删除")
    @PostMapping(value = "/remove/{id}")
    @ResponseBody
    public CommonResult<Integer> remove(@PathVariable("id") Integer id) {
        try {
            return CommonResult.success(ssFcstModelParamsService.remove(id));
        } catch (Exception ex) {
            return CommonResult.failed(ex.getMessage());
        }
    }
}
