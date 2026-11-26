package com.bixww.ss.controller;

import com.bixww.ss.model.SsAiRagStrategy;
import com.bixww.ss.query.SsAiQuery;
import com.bixww.ss.service.SsAiRagStrategyService;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ss/ai/ragStrategy")
public class SsAiRagStrategyController {

    @Autowired
    private SsAiRagStrategyService service;

    @ApiOperation("RAG策略列表")
    @GetMapping("/list")
    public CommonResult<List<SsAiRagStrategy>> list(SsAiQuery query) {
        return CommonResult.success(service.list(query));
    }

    @ApiOperation("RAG策略新增")
    @PostMapping("/save")
    public CommonResult<Integer> save(@RequestBody SsAiRagStrategy model) {
        return CommonResult.success(service.save(model));
    }

    @ApiOperation("RAG策略更新")
    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody SsAiRagStrategy model) {
        return CommonResult.success(service.update(model));
    }

    @ApiOperation("RAG策略删除")
    @PostMapping("/delete")
    public CommonResult<Integer> delete(@RequestBody SsAiQuery query) {
        return CommonResult.success(service.deleteById(query));
    }

    @ApiOperation("RAG策略批量删除")
    @PostMapping("/deleteMultiple")
    public CommonResult<Integer> deleteMultiple(@RequestBody ArrayList<String> idList) {
        return CommonResult.success(service.deleteMultiple(idList));
    }

    @ApiOperation("RAG测试")
    @PostMapping("/test")
    public CommonResult<Map<String, Object>> test(@RequestBody Map<String, Object> body) {
        Integer strategyId = body.get("strategyId") == null ? null : Integer.valueOf(String.valueOf(body.get("strategyId")));
        String question = body.get("question") == null ? "" : String.valueOf(body.get("question"));
        Map<String, Object> result = new HashMap<>();
        result.put("message", service.test(question, strategyId));
        return CommonResult.success(result);
    }
}
