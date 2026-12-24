package com.bixww.forecast.objects.controller;

import com.bixww.forecast.objects.model.SsFcstObjectsBoundary;
import com.bixww.forecast.objects.service.SsFcstObjectsBoundaryService;
import com.bixww.common.vo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@Tag(name = "流域边界", description = "流域边界")
@RequestMapping(value = "/forecast/objects/boundary")
public class FcstObjectsBoundaryController {
    @Autowired
    private SsFcstObjectsBoundaryService ssFcstObjectsBoundaryService;

    @Operation(summary ="断面查询")
    @GetMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<SsFcstObjectsBoundary>> list(@RequestParam(name = "objectsId") String objectsId) {
        List<SsFcstObjectsBoundary> list = ssFcstObjectsBoundaryService.list(objectsId);
        return CommonResult.success(list);
    }
}
