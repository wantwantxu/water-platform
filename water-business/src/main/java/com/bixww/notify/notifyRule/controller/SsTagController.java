package com.bixww.notify.notifyRule.controller;

import com.bixww.notify.notifyRule.model.SsTag;
import com.bixww.notify.notifyRule.service.SsTagService;
import com.bixww.xcommon.vo.CommonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping(value = "/ss/notify/tag")
public class SsTagController {

    @Autowired
    private SsTagService service;

    /**
     * 值班中心值班人员接口
     * @return
     */
    @RequestMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<SsTag>> list() {
        List<SsTag> list = service.list();
        return CommonResult.success(list);
    }

    /**
     * 保存
     * @return
     */
    @RequestMapping(value = "/save")
    @ResponseBody
    public CommonResult<Integer> save(@RequestBody SsTag tag) {
        int result = service.save(tag);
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
    public CommonResult<Integer> update(@RequestBody SsTag tag) {
        int result = service.update(tag);
        return CommonResult.success(result);
    }
}
