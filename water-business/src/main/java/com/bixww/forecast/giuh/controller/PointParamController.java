package com.bixww.forecast.giuh.controller;

import com.bixww.forecast.giuh.service.PointParamService;
import com.bixww.forecast.giuh.vo.PointParamVo;
import com.bixww.common.vo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@Tag(name = "点位参数配置", description = "点位参数配置")
@RequestMapping(value = "/forecast/pointParam")
public class PointParamController {
    @Autowired
    private PointParamService pointParamService;

    @Operation(summary ="修改")
    @PostMapping(value = "/update")
    @ResponseBody
    public CommonResult<String> update(@RequestBody PointParamVo pointParamVo) {
        try{
            pointParamService.update(pointParamVo);
            return CommonResult.success("操作成功！");
        }catch (Exception ex){
            return CommonResult.failed("操作失败！");
        }
    }
}
