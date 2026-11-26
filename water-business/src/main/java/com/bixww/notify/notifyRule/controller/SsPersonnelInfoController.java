package com.bixww.notify.notifyRule.controller;

import com.bixww.notify.notifyRule.model.SsPersonnelInfo;
import com.bixww.notify.notifyRule.query.PersonnelInfoQuery;
import com.bixww.notify.notifyRule.service.SsPersonnelInfoService;
import com.bixww.xcommon.vo.CommonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping(value = "/ss/notify/personnelInfo")
public class SsPersonnelInfoController {

    @Autowired
    private SsPersonnelInfoService service;

    /**
     * 值班中心值班人员接口
     * @return
     */
    @RequestMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<SsPersonnelInfo>> list(PersonnelInfoQuery query) {
        List<SsPersonnelInfo> list = service.list(query);
        return CommonResult.success(list);
    }

    /**
     * 保存
     * @return
     */
    @RequestMapping(value = "/save")
    @ResponseBody
    public CommonResult<Integer> save(@RequestBody SsPersonnelInfo staff) {
        int result = service.save(staff);
        return CommonResult.success(result);
    }

    /**
     * 删除
     * @return
     */
    @RequestMapping(value = "/delete")
    @ResponseBody
    public CommonResult<Integer> delete(@RequestParam(name = "id") Integer id) {
        int result = service.delete(id);
        return CommonResult.success(result);
    }

    /**
     * 修改
     * @return
     */
    @RequestMapping(value = "/update")
    @ResponseBody
    public CommonResult<Integer> update(@RequestBody SsPersonnelInfo staff) {
        int result = service.update(staff);
        return CommonResult.success(result);
    }
}
