package com.bixww.forecast.objects.controller;

import com.bixww.forecast.objects.model.SsFcstObjects;
import com.bixww.forecast.objects.service.SsFcstObjectsBoundaryService;
import com.bixww.forecast.objects.service.SsFcstObjectsService;
import com.bixww.forecast.giuh.vo.FcstObjectsBoundaryVo;
import com.bixww.common.vo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.geotools.api.referencing.FactoryException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@Controller
@Tag(name = "流域", description = "流域")
@RequestMapping(value = "/forecast/objects")
public class FcstObjectsController {
    @Autowired
    private SsFcstObjectsService ssFcstObjectsService;

    @Autowired
    private SsFcstObjectsBoundaryService ssFcstObjectsBoundaryService;

    @Operation(summary ="断面查询")
    @GetMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<SsFcstObjects>> list() {
        List<SsFcstObjects> list = ssFcstObjectsService.list();
        return CommonResult.success(list);
    }

    @Operation(summary ="保存")
    @PostMapping(value = "/save")
    @ResponseBody
    public CommonResult<Integer> save(@RequestBody List<FcstObjectsBoundaryVo> fcstObjectsBoundaryVoList) throws IOException, FactoryException {
        return CommonResult.success(ssFcstObjectsService.save(fcstObjectsBoundaryVoList));
    }

    @Operation(summary ="删除")
    @PostMapping(value = "/remove/{id}")
    @ResponseBody
    public CommonResult<Object> remove(@PathVariable("id") String id) {
        return  ssFcstObjectsService.remove(id);
    }
}
