package com.bixww.ss.controller;
import com.bixww.ss.model.SsDutyUser;
import com.bixww.ss.query.SsDutyQuery;
import com.bixww.ss.service.impl.SsDutyUserServiceImpl;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletResponse;
import java.util.List;


@Slf4j
@RestController
@RequestMapping(value = "/ssdutyuser")
public class SsDutyUserController {

    @Autowired
    private SsDutyUserServiceImpl service;

    /**
     * 值班管理接口
     * @return
     */
    @RequestMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<SsDutyUser>> listNew(SsDutyQuery query) {
        List<SsDutyUser> list = service.list(query);
        return CommonResult.success(list);
    }

    /**
     * 添加
     * @param user
     * @return
     */
    @RequestMapping(value = "/insert")
    @ResponseBody
    public CommonResult<Integer> insert(@RequestBody SsDutyUser user){
        Integer integer = service.insertDutyUser(user);
        return CommonResult.success(integer);

    }

    /**
     * 修改
     * @param user
     * @return
     */

    @RequestMapping(value = "/updateById")
    @ResponseBody
    public CommonResult<Integer> update(@RequestBody SsDutyUser user){
        Integer integer = service.updateDutyUser(user);
        return CommonResult.success(integer);
    }


    /**
     * 单个删除
     * @param query
     * @return
     */
    @RequestMapping(value = "/delete",method = RequestMethod.POST)
    @ResponseBody
    private CommonResult<Integer> delete(@RequestBody SsDutyUser query){
        int count = service.delete(query);
        return CommonResult.success(count);
    }

    /**
     * 批量删除
     * @param idList
     * @return
     */
    @RequestMapping(value = "/deleteMultiple")
    @ResponseBody
    public CommonResult<Integer> delete(@RequestBody List<String> idList){
        Integer integer = service.deleteById(idList);
        return CommonResult.success(integer);

    }


    /**
     * excel导出
     * @param response
     * @param query
     */
    @RequestMapping(value = "/exportData",method = RequestMethod.POST)
    @ApiOperation(value = "Excel导出")
    public void exportData(HttpServletResponse response, SsDutyQuery query){
        service.exportData(response,query);
    }

}
