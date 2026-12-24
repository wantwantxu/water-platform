package com.bixww.forecast.giuh.controller;

import com.bixww.forecast.giuh.model.RiverNet;
import com.bixww.forecast.giuh.service.RiverNetService;
import com.bixww.common.vo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
@Tag(name = "河网", description = "河网")
@RequestMapping(value = "/forecast/riverNet")
public class RiverNetController {
    @Autowired
    private RiverNetService riverNetService;

    @Operation(summary ="河网查询")
    @GetMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<RiverNet>> list(String objectsId) {
        List<RiverNet> list = riverNetService.list(objectsId);
        return CommonResult.success(list);
    }
}
