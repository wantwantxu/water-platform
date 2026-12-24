package com.bixww.forecast.cascade.controller;

import com.bixww.forecast.cascade.dto.CascadeResultDTO;
import com.bixww.forecast.cascade.query.CascadeQuery;
import com.bixww.forecast.cascade.service.CascadeService;
import com.bixww.forecast.objects.config.ForecastModelType;
import com.bixww.forecast.objects.model.SsFcstPlanResults;
import com.bixww.forecast.objects.service.SsFcstPlanResultsService;
import com.bixww.common.vo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "梯级预报", description = "梯级河道洪水演算")
@RequestMapping("/forecast/cascade")
public class CascadeController {
    @Autowired
    private CascadeService cascadeService;
    @Autowired
    private SsFcstPlanResultsService ssFcstPlanResultsService;

    @Operation(summary = "查询梯级预报结果（不落库）")
    @GetMapping("/getResult")
    public CommonResult<List<CascadeResultDTO>> getForecast(CascadeQuery query) {
        return CommonResult.success(cascadeService.getResult(query));
    }

    @Operation(summary = "运行梯级预报并可落库")
    @PostMapping("/run")
    public CommonResult<Map<String, Object>> run(@RequestBody CascadeQuery query,
                            @RequestParam(required = false, defaultValue = "true") Boolean persist,
                            @RequestParam(required = false) Integer modelId) {
        List<CascadeResultDTO> rows = cascadeService.getResult(query);
        int saved = 0;
        if (persist == null || persist) {
            saved = persistCascadeResults(rows, query.getPlanId(),
                    modelId != null ? modelId : ForecastModelType.MUSKINGUM.getId());
        }
        Map<String, Object> data = new HashMap<>();
        data.put("saved", saved);
        data.put("rows", rows);
        return CommonResult.success(data);
    }

    private int persistCascadeResults(List<CascadeResultDTO> rows, Integer planId, Integer modelId) {
        if (rows == null || rows.isEmpty()) {
            return 0;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        List<SsFcstPlanResults> list = new ArrayList<>();
        for (CascadeResultDTO row : rows) {
            SsFcstPlanResults r = new SsFcstPlanResults();
            r.setPlanId(planId);
            r.setModelId(modelId);
            r.setObjectsId(row.getObjectsId());
            r.setZ(row.getZ());
            r.setQ(row.getQ());
            try {
                if (row.getTm() != null) {
                    r.setTm(sdf.parse(row.getTm()));
                }
            } catch (Exception ignored) {
            }
            list.add(r);
        }
        return ssFcstPlanResultsService.save(list);
    }
}
