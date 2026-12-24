package com.bixww.forecast.cascade.controller;

import com.bixww.forecast.cascade.model.SsFcstReachRel;
import com.bixww.forecast.cascade.service.SsFcstReachRelService;
import com.bixww.common.vo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "梯级河段关系", description = "梯级预报河段拓扑配置")
@RequestMapping("/forecast/reachRel")
public class ReachRelController {

    @Autowired
    private SsFcstReachRelService ssFcstReachRelService;

    @Operation(summary = "全部河段关系")
    @GetMapping("/list")
    public CommonResult<List<SsFcstReachRel>> list() {
        return CommonResult.success(ssFcstReachRelService.listAll());
    }

    @Operation(summary = "按根站展开下游拓扑")
    @GetMapping("/listByRoot")
    public CommonResult<List<SsFcstReachRel>> listByRoot(@RequestParam String rootStcd) {
        return CommonResult.success(ssFcstReachRelService.listDownstreamStcd(rootStcd));
    }

    @Operation(summary = "保存/更新河段关系")
    @PostMapping("/save")
    public CommonResult<Boolean> save(@RequestBody SsFcstReachRel rel) {
        return CommonResult.success(ssFcstReachRelService.saveOrUpdate(rel));
    }

    @Operation(summary = "批量保存河段关系")
    @PostMapping("/batchSave")
    public CommonResult<Integer> batchSave(@RequestBody List<SsFcstReachRel> list) {
        if (list == null || list.isEmpty()) {
            return CommonResult.success(0);
        }
        int n = 0;
        for (SsFcstReachRel rel : list) {
            if (ssFcstReachRelService.saveOrUpdate(rel)) {
                n++;
            }
        }
        return CommonResult.success(n);
    }

    @Operation(summary = "删除河段关系")
    @PostMapping("/remove/{id}")
    public CommonResult<Boolean> remove(@PathVariable Integer id) {
        return CommonResult.success(ssFcstReachRelService.removeById(id));
    }
}
