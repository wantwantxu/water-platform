package com.bixww.forecast.objects.controller;

import com.bixww.forecast.objects.dto.FcstObjectsBoundaryDto;
import com.bixww.forecast.objects.dto.FcstPlanRelStationDto;
import com.bixww.forecast.objects.model.SsFcstPlanRelStation;
import com.bixww.forecast.objects.model.SsFcstObjectsBoundary;
import com.bixww.forecast.objects.service.SsFcstObjectsBoundaryService;
import com.bixww.forecast.objects.service.SsFcstPlanRelStationService;
import com.bixww.common.vo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.geotools.api.referencing.FactoryException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.IOException;
import java.util.List;

@Controller
@Tag(name = "流域测站关联信息", description = "流域测站关联信息")
@RequestMapping(value = "/forecast/planRelStation")
public class FcstPlanRelStationController {
    @Autowired
    private SsFcstPlanRelStationService ssFcstPlanRelStationService;
    @Autowired
    private SsFcstObjectsBoundaryService ssFcstObjectsBoundaryService;

    @Operation(summary ="流域查询")
    @GetMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<SsFcstPlanRelStation>> list(@RequestParam(required = false) String objectsId) {
        List<SsFcstPlanRelStation> list = ssFcstPlanRelStationService.list(objectsId);
        return CommonResult.success(list);
    }

    @Operation(summary ="根据预报对象ID、模型ID得到关联的测站")
    @GetMapping(value = "/listRelStcd")
    @ResponseBody
    public CommonResult<List<FcstPlanRelStationDto>> listRelStcd(@RequestParam(required = false) String objectsId, @RequestParam(required = false) Integer modelId) {
        return CommonResult.success(ssFcstPlanRelStationService.listRelStcd(objectsId, modelId));
    }

    @Operation(summary ="得到自动关联的测站列表")
    @GetMapping(value = "/getAutoRel")
    @ResponseBody
    public CommonResult<List<SsFcstPlanRelStation>> getAutoRel(@RequestParam String objectsId) {
        List<SsFcstObjectsBoundary> ssFcstObjectsBoundaryList = ssFcstObjectsBoundaryService.list(objectsId);
        try {
            List<FcstObjectsBoundaryDto> list = ssFcstPlanRelStationService.getRelStcd(ssFcstObjectsBoundaryList);
            List<SsFcstPlanRelStation> ssFcstPlanRelStationList = ssFcstPlanRelStationService.calculateWeight(list);
            return CommonResult.success(ssFcstPlanRelStationList);
        } catch (IOException | FactoryException e) {
            e.printStackTrace();
        }
        return CommonResult.failed();
    }

    @Operation(summary ="保存新的方案")
    @GetMapping(value = "/save")
    @ResponseBody
    public CommonResult<Integer> save(FcstPlanRelStationDto fcstPlanRelStationDto) {
        try {
            return CommonResult.success(ssFcstPlanRelStationService.save(fcstPlanRelStationDto));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return CommonResult.failed();
    }

    @Operation(summary ="自动关联测站")
    @GetMapping(value = "/saveAutoRel")
    @ResponseBody
    public CommonResult<Integer> saveAutoRel() {
        List<SsFcstObjectsBoundary> ssFcstObjectsBoundaryList = ssFcstObjectsBoundaryService.list();
        try {
            return CommonResult.success(ssFcstPlanRelStationService.saveAll(ssFcstObjectsBoundaryList));
        } catch (IOException | FactoryException e) {
            e.printStackTrace();
        }
        return CommonResult.failed();
    }
}
