package com.bixww.ss.controller;

import com.bixww.ss.model.SsAiAgentWorkflow;
import com.bixww.ss.query.SsAiQuery;
import com.bixww.ss.service.SsAiAgentWorkflowService;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ss/ai/agentWorkflow")
public class SsAiAgentWorkflowController {

    @Autowired
    private SsAiAgentWorkflowService service;

    @ApiOperation("Agent工作流列表")
    @GetMapping("/list")
    public CommonResult<List<SsAiAgentWorkflow>> list(SsAiQuery query) {
        return CommonResult.success(service.list(query));
    }

    @ApiOperation("Agent工作流新增")
    @PostMapping("/save")
    public CommonResult<Integer> save(@RequestBody SsAiAgentWorkflow model) {
        return CommonResult.success(service.save(model));
    }

    @ApiOperation("Agent工作流更新")
    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody SsAiAgentWorkflow model) {
        return CommonResult.success(service.update(model));
    }

    @ApiOperation("Agent工作流删除")
    @PostMapping("/delete")
    public CommonResult<Integer> delete(@RequestBody SsAiQuery query) {
        return CommonResult.success(service.deleteById(query));
    }

    @ApiOperation("Agent工作流批量删除")
    @PostMapping("/deleteMultiple")
    public CommonResult<Integer> deleteMultiple(@RequestBody ArrayList<String> idList) {
        return CommonResult.success(service.deleteMultiple(idList));
    }

    @ApiOperation("Agent工作流启停切换")
    @PostMapping("/toggleStatus/{id}")
    public CommonResult<Integer> toggleStatus(@PathVariable Integer id) {
        return CommonResult.success(service.toggleStatus(id));
    }

    @ApiOperation("运行Agent工作流")
    @PostMapping("/run/{id}")
    public CommonResult<Map<String, Object>> run(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        result.put("message", service.run(id));
        return CommonResult.success(result);
    }
}
