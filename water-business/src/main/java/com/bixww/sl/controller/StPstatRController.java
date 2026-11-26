package com.bixww.sl.controller;

import com.bixww.sl.dto.StPstatRDto;
import com.bixww.sl.query.StQuery;
import com.bixww.sl.service.StPstatRService;
import com.bixww.xcommon.annotation.JacksonRequestBody;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * @description 降水量统计表Controller
 * @author water-platform
 * @date 2021-03-20 10:12:18
 */
@Controller
@Api(tags = "stPstatR", description = "降水量统计表")
@RequestMapping(value = "/stPstatR")
public class StPstatRController {

    @Autowired
    private StPstatRService stPstatRService;

    @ApiOperation("降水量统计表分页查询")
    @RequestMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<StPstatRDto>> list(StQuery query) {
        List<StPstatRDto> list = stPstatRService.list(query);
        return CommonResult.success(list);
    }

    /**
     * 新增
     * @author water-platform
     * @date 2021/03/20
     **/
    @ApiOperation("降水量统计表新增")
    @RequestMapping("/save")
    @ResponseBody
    public CommonResult<Integer> save(@Valid @RequestBody StPstatRDto query){
        int count = stPstatRService.insertStPstatR(query);
        return CommonResult.success(count);
    }

    /**
     * 刪除
     * @author water-platform
     * @date 2021/03/20
     **/
    @ApiOperation("降水量统计表删除")
    @RequestMapping("/delete")
    @ResponseBody
    public CommonResult<Integer> delete(@Valid @JacksonRequestBody StQuery query){
        int count = stPstatRService.delete(query);
        return CommonResult.success(count);
    }

    /**
     * 更新
     * @author water-platform
     * @date 2021/03/20
     **/
    @ApiOperation("降水量统计表修改")
    @RequestMapping("/update")
    @ResponseBody
    public CommonResult<Integer> update(@Valid @RequestBody StPstatRDto query){
        int count = stPstatRService.update(query);
        return CommonResult.success(count);
    }

}
