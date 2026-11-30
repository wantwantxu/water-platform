package com.bixww.ss.controller;

import com.bixww.ss.model.SsStcdDamage;
import com.bixww.ss.query.SsStcdDamageQuery;
import com.bixww.ss.service.SsStcdDamageService;
import com.bixww.common.vo.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/ss/stcd/damage")
public class SsStcdDamageController {

    @Autowired
    private SsStcdDamageService ssStcdDamageService;

    @RequestMapping("/list")
    public CommonResult<List<SsStcdDamage>> list(SsStcdDamageQuery ssStcdDamageQuery){
        return CommonResult.success(ssStcdDamageService.list(ssStcdDamageQuery));
    }
    @PostMapping("/insert")
    public CommonResult<Integer> insert(@RequestBody SsStcdDamageQuery ssStcdDamageQuery){
        try {
            // 尝试插入数据
            int result = ssStcdDamageService.insert(ssStcdDamageQuery);
            return CommonResult.success(result);
        } catch (Exception e) {
            // 处理异常情况
            return CommonResult.failed("数据插入失败，请检查数据是否重复或是否存在其他问题。");
        }
    }
    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody SsStcdDamageQuery ssStcdDamageQuery){
        return CommonResult.success(ssStcdDamageService.update(ssStcdDamageQuery));
    }
    @PostMapping("/delete")
    public CommonResult<Integer> delete(@RequestBody SsStcdDamageQuery ssStcdDamageQuery){
        return CommonResult.success(ssStcdDamageService.delete(ssStcdDamageQuery));
    }
    @PostMapping("/deleteMultiple")
    public CommonResult<Integer> deleteMultiple(@RequestBody ArrayList<String> stcds){
        return CommonResult.success(ssStcdDamageService.deleteMultiple(stcds));
    }
}
