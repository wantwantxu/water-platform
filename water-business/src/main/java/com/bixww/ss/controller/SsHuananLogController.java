package com.bixww.ss.controller;
import com.bixww.ss.model.SsHuananLog;
import com.bixww.ss.query.SsHuananLogQuery;
import com.bixww.ss.service.impl.SsHuananLogServiceImpl;
import com.bixww.common.vo.CommonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@Slf4j
@RestController
@RequestMapping(value = "/ss/huananLog")
public class SsHuananLogController {


    @Autowired
    private SsHuananLogServiceImpl service;

    /**
     * 华南日志接口
     * @return
     */
    @RequestMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<SsHuananLog>> listNew(SsHuananLogQuery query) {
        List<SsHuananLog> list = service.list(query);
        return CommonResult.success(list);
    }

}
