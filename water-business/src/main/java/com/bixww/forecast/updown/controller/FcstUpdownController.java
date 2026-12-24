package com.bixww.forecast.updown.controller;

import com.bixww.forecast.objects.config.ForecastModelType;
import com.bixww.forecast.objects.model.SsFcstPlanResults;
import com.bixww.forecast.objects.service.SsFcstPlanResultsService;
import com.bixww.forecast.updown.dto.FcstResultDto;
import com.bixww.forecast.updown.model.SsFcstUpdownRelation;
import com.bixww.forecast.updown.query.FcstResultQuery;
import com.bixww.forecast.updown.service.FcstUpdownCalculatorService;
import com.bixww.common.vo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "上下游关系法计算", description = "基于上下游关系法的洪水预报计算接口")
@RequestMapping(value = "/forecast/updown")
public class FcstUpdownController {
    @Autowired
    private FcstUpdownCalculatorService fcstUpdownCalculatorService;
    @Autowired
    private SsFcstPlanResultsService ssFcstPlanResultsService;

    @Operation(summary = "得到配置")
    @GetMapping("/getByDownStcd")
    public CommonResult<SsFcstUpdownRelation> getByDownStcd(@RequestParam String downStcd) {
        return CommonResult.success(fcstUpdownCalculatorService.getByDownStcd(downStcd));
    }

    @Operation(summary = "保存上下游关系配置")
    @PostMapping({"/saveOrUpdateRelation", "/saveRelation"})
    public CommonResult<Integer> saveRelation(@RequestBody SsFcstUpdownRelation ssFcstUpdownRelation) {
        Long id = ssFcstUpdownRelation.getId();
        int result;
        if (null != id) {
            result = fcstUpdownCalculatorService.updateRelation(ssFcstUpdownRelation);
        } else {
            result = fcstUpdownCalculatorService.saveRelation(ssFcstUpdownRelation);
        }
        return CommonResult.success(result);
    }

    @Operation(summary = "查询预报过程")
    @GetMapping("/listResult")
    public CommonResult<List<FcstResultDto>> listResult(FcstResultQuery query) {
        return CommonResult.success(fcstUpdownCalculatorService.listResult(query));
    }

    @Operation(summary = "运行上下游关系法预报并落库")
    @PostMapping("/run")
    public CommonResult<Map<String, Object>> run(@RequestBody(required = false) FcstResultQuery query) {
        if (query == null) {
            query = new FcstResultQuery();
        }
        List<FcstResultDto> resultList = fcstUpdownCalculatorService.listResult(query);
        List<SsFcstPlanResults> saveList = new ArrayList<>();
        for (FcstResultDto dto : resultList) {
            SsFcstPlanResults row = new SsFcstPlanResults();
            row.setPlanId(dto.getPlanId());
            row.setModelId(dto.getModelId() != null ? dto.getModelId() : ForecastModelType.UPDOWN.getId());
            row.setObjectsId(dto.getStcd());
            row.setZ(dto.getZ());
            row.setQ(dto.getQ());
            row.setTm(dto.getTm());
            saveList.add(row);
        }
        int saved = ssFcstPlanResultsService.save(saveList);
        Map<String, Object> data = new HashMap<>();
        data.put("saved", saved);
        data.put("rows", resultList);
        return CommonResult.success(data);
    }

    @Operation(summary = "执行上下游关系参数率定")
    @PostMapping("/calibrate")
    public CommonResult<SsFcstUpdownRelation> calibrate(@RequestBody SsFcstUpdownRelation relation) {
        if (relation == null || relation.getDownStcd() == null) {
            return CommonResult.failed("downStcd 不能为空");
        }
        SsFcstUpdownRelation current = relation.getId() != null
                ? relation
                : fcstUpdownCalculatorService.getByDownStcd(relation.getDownStcd());
        if (current == null) {
            return CommonResult.failed("未找到上下游关系配置，请先保存");
        }
        // 允许前端覆盖滞时扫描范围
        if (relation.getLagMin() != null) current.setLagMin(relation.getLagMin());
        if (relation.getLagMax() != null) current.setLagMax(relation.getLagMax());
        if (relation.getUpStcd() != null) current.setUpStcd(relation.getUpStcd());
        if (relation.getElementType() != null) current.setElementType(relation.getElementType());
        if (relation.getModelType() != null) current.setModelType(relation.getModelType());
        fcstUpdownCalculatorService.updateCalibration(current);
        return CommonResult.success(fcstUpdownCalculatorService.getByDownStcd(current.getDownStcd()));
    }
}
