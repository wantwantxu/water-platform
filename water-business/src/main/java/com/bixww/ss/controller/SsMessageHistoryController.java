package com.bixww.ss.controller;

import com.bixww.ss.dto.SsMessageHistoryDto;
import com.bixww.ss.query.SsMessageQuery;
import com.bixww.ss.query.SsQuery;
import com.bixww.ss.service.SsMessageHistoryService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/ss/messageHistory")
public class SsMessageHistoryController {

    @Autowired
    private SsMessageHistoryService service;


    @ApiOperation("消息历史记录查询")
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    @ResponseBody
    private CommonResult<List<SsMessageHistoryDto>> list(SsMessageQuery query) {
        return CommonResult.success(service.list(query));
    }
}
