package com.bixww.forecast.floodrouting.controller;

import com.bixww.forecast.cascade.dto.CascadeResultDTO;
import com.bixww.forecast.floodrouting.query.FloodRoutingQuery;
import com.bixww.forecast.floodrouting.service.FloodRoutingService;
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

/**
 * 马斯京根 / 多站洪水演进
 */
@RestController
@Tag(name = "马斯京根洪水演进", description = "马斯京根河道演算与多站洪水传播")
@RequestMapping("/forecast/muskingum")
public class MuskingumController {

    @Autowired
    private FloodRoutingService floodRoutingService;
    @Autowired
    private SsFcstPlanResultsService ssFcstPlanResultsService;

    @Operation(summary = "运行马斯京根/洪水演进并落库")
    @PostMapping("/run")
    public CommonResult<Map<String, Object>> run(@RequestBody FloodRoutingQuery query,
                            @RequestParam(required = false, defaultValue = "true") Boolean persist) {
        List<CascadeResultDTO> rows = floodRoutingService.route(query);
        int saved = 0;
        if (persist == null || persist) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            List<SsFcstPlanResults> list = new ArrayList<>();
            for (CascadeResultDTO row : rows) {
                SsFcstPlanResults r = new SsFcstPlanResults();
                r.setPlanId(query.getPlanId());
                r.setModelId(ForecastModelType.MUSKINGUM.getId());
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
            saved = ssFcstPlanResultsService.save(list);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("saved", saved);
        data.put("rows", rows);
        return CommonResult.success(data);
    }
}
