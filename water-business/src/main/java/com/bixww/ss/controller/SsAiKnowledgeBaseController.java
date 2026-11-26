package com.bixww.ss.controller;

import com.bixww.ss.model.SsAiKnowledgeBase;
import com.bixww.ss.query.SsAiQuery;
import com.bixww.ss.service.SsAiKnowledgeBaseService;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/ss/ai/knowledgeBase")
public class SsAiKnowledgeBaseController {

    @Autowired
    private SsAiKnowledgeBaseService service;

    @ApiOperation("AI知识库列表")
    @GetMapping("/list")
    public CommonResult<List<SsAiKnowledgeBase>> list(SsAiQuery query) {
        return CommonResult.success(service.list(query));
    }

    @ApiOperation("AI知识库新增")
    @PostMapping("/save")
    public CommonResult<Integer> save(@RequestBody SsAiKnowledgeBase model) {
        return CommonResult.success(service.save(model));
    }

    @ApiOperation("AI知识库更新")
    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody SsAiKnowledgeBase model) {
        return CommonResult.success(service.update(model));
    }

    @ApiOperation("AI知识库删除")
    @PostMapping("/delete")
    public CommonResult<Integer> delete(@RequestBody SsAiQuery query) {
        return CommonResult.success(service.deleteById(query));
    }

    @ApiOperation("AI知识库批量删除")
    @PostMapping("/deleteMultiple")
    public CommonResult<Integer> deleteMultiple(@RequestBody ArrayList<String> idList) {
        return CommonResult.success(service.deleteMultiple(idList));
    }

    @ApiOperation("触发知识库向量构建")
    @PostMapping("/triggerBuild/{id}")
    public CommonResult<Integer> triggerBuild(@PathVariable Integer id) {
        return CommonResult.success(service.triggerBuild(id));
    }
}
