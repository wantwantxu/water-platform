package com.bixww.notify.notifyRule.controller;

import com.bixww.notify.notifyRule.dto.RelPersonnelAndTagDTO;
import com.bixww.notify.notifyRule.dto.TagWithPersonnelDTO;
import com.bixww.notify.notifyRule.query.PersonnelTagQuery;
import com.bixww.notify.notifyRule.service.SsRelPersonnelTagService;
import com.bixww.xcommon.vo.CommonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping(value = "/ss/notify/relPersonnelTag")
public class SsRelPersonnelTagController {

    @Autowired
    private SsRelPersonnelTagService service;


    @RequestMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<RelPersonnelAndTagDTO>> list(PersonnelTagQuery query) {
        List<RelPersonnelAndTagDTO> list = service.list(query);
        return CommonResult.success(list);
    }

    /**
     * 按标签分组查询人员树（一级标签，二级人员）。
     */
    @RequestMapping(value = "/treeList")
    @ResponseBody
    public CommonResult<List<TagWithPersonnelDTO>> treeList() {
        List<TagWithPersonnelDTO> tree = service.treeList();
        return CommonResult.success(tree);
    }

    /**
     * 保存
     *
     * @return
     */
    @RequestMapping(value = "/save")
    @ResponseBody
    public CommonResult<Integer> save(@RequestBody RelPersonnelAndTagDTO relStaffAndTag) {
        try {
            int result = service.save(relStaffAndTag);
            return CommonResult.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return CommonResult.failed();
        }
    }

    /**
     * 删除
     *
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
     *
     * @return
     */
    @RequestMapping(value = "/update")
    @ResponseBody
    public CommonResult<Integer> update(@RequestBody RelPersonnelAndTagDTO relStaffAndTag) {
        try {
            int result = service.update(relStaffAndTag);
            return CommonResult.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return CommonResult.failed();
        }
    }
}
