package com.bixww.ss.controller;

import com.bixww.ss.model.SsDataReceptionExp;
import com.bixww.ss.query.SsYbjlQuery;
import com.bixww.ss.service.SsDataReceptionExpService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
@Api(tags = "SsDataReceptionExp", description = "数据异常记录表")
@RequestMapping( value = "/ssDataReceptionExp")
public class SsDataReceptionExpController{

    @Autowired
    private SsDataReceptionExpService service;

    @RequestMapping(value =  "/list",method = RequestMethod.GET)
    @ResponseBody
    private CommonResult<List<SsDataReceptionExp>> list(SsYbjlQuery ssYbjlQuery){
        List<SsDataReceptionExp> list = service.list(ssYbjlQuery);
        return CommonResult.success(list);
    }
}
