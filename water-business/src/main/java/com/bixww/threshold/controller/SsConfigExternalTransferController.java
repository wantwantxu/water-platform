package com.bixww.threshold.controller;

import com.bixww.threshold.model.SsConfigExternalTransfer;
import com.bixww.threshold.service.SsConfigExternalTransferService;
import com.bixww.duty.query.ExternalTransferConfigQuery;
import com.bixww.xcommon.vo.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@RestController
@RequestMapping("/ss/duty/externalTransferConfig")
public class SsConfigExternalTransferController {

    private static final Logger log = LoggerFactory.getLogger(SsConfigExternalTransferController.class);
    @Autowired
    private SsConfigExternalTransferService service;

    @GetMapping("/list")
    public CommonResult<List<SsConfigExternalTransfer>> list(ExternalTransferConfigQuery query) {
        return CommonResult.success(service.list(query));
    }

    @PostMapping("/save")
    public CommonResult<Integer> save(@RequestBody SsConfigExternalTransfer config) {
        try {
            return CommonResult.success(service.save(config));
        }catch (Exception e){
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }
    @PostMapping("/saveOrUpdate")
    public CommonResult<Integer> saveOrUpdate(@RequestBody SsConfigExternalTransfer config) {
        try {
            return CommonResult.success(service.saveOrUpdate(config));
        }catch (Exception e){
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }
    @GetMapping("/delete")
    public CommonResult<Integer> delete(@RequestParam(name = "id") Integer id) {
        try {
            return CommonResult.success(service.delete(id));
        }catch (Exception e){
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }
}
