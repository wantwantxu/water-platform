package com.bixww.forecast.objects.controller;

import com.bixww.forecast.objects.model.SsFcstModel;
import com.bixww.forecast.objects.service.SsFcstModelService;
import com.bixww.common.vo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
@Tag(name = "预报模型", description = "预报模型")
@RequestMapping(value = "/forecast/model")
public class FcstModelController {
    @Autowired
    private SsFcstModelService ssFcstModelService;

    @Operation(summary ="流域查询")
    @GetMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<SsFcstModel>> list() {
        List<SsFcstModel> list = ssFcstModelService.list();
        return CommonResult.success(list);
    }
}
