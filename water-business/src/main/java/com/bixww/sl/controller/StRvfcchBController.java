package com.bixww.sl.controller;

import com.bixww.sl.dto.StRvfcchBDto;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.sl.service.StRvfcchBService;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.validation.Valid;
import java.util.List;

/**
 * @description 测站基本属性表Controller
 * @author water-platform
 * @date 2021-03-25 21:56:25
 */
@Controller
@Api(tags = "stRvfcchB", description = "河道防洪指标")
@RequestMapping(value = "/sl/stRvfcchB")
public class StRvfcchBController {

    @Autowired
    private StRvfcchBService stRvfcchBService;

    @ApiOperation("河道防洪指标详情")
    @RequestMapping(value = "/get")
    @ResponseBody
    public CommonResult<StRvfcchBDto> get(@RequestParam(name = "stcd") String stcd) {
        StRvfcchBDto stRvfcchBDto = stRvfcchBService.get(stcd);
        return CommonResult.success(stRvfcchBDto);
    }

    @ApiOperation("河道防洪指标查询")
    @RequestMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<StRvfcchBDto>> list(StationTimeSeriesQuery query) {
        List<StRvfcchBDto> list = stRvfcchBService.list(query);
        return CommonResult.success(list);
    }

    /**
     * 新增
     * @author water-platform
     * @date 2021/03/25
     **/
    @ApiOperation("河道防洪指标表新增")
    @RequestMapping("/save")
    @ResponseBody
    public CommonResult<Integer> save(@Valid @RequestBody StRvfcchBDto stRvfcchBDTO){
        int count = stRvfcchBService.insertStRvfcchB(stRvfcchBDTO);
        return CommonResult.success(count);
    }

    /**
     * 刪除
     * @author water-platform
     * @date 2021/03/25
     **/
    @ApiOperation("河道防洪指标表删除")
    @RequestMapping("/delete/{id}")
    @ResponseBody
    public CommonResult<Integer> delete(@RequestParam String stcd){
        int count = stRvfcchBService.delete(stcd);
        return CommonResult.success(count);
    }

    /**
     * 更新
     * @author water-platform
     * @date 2021/03/25
     **/
    @ApiOperation("河道防洪指标表修改")
    @RequestMapping("/update/{id}")
    @ResponseBody
    public CommonResult<Integer> update(@Valid @RequestBody StRvfcchBDto stRvfcchBDTO){
        int count = stRvfcchBService.update(stRvfcchBDTO);
        return CommonResult.success(count);
    }
}
