package com.bixww.ss.controller;
import com.bixww.ss.dto.SsDangerAreaInfoExportDto;
import com.bixww.ss.model.SsDangerAreaInfo;
import com.bixww.ss.query.StQuery;
import com.bixww.ss.service.SsDangerAreaInfoService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@Api(tags = "SsDangerAreaInfo", description = "山洪危险区表")
@RequestMapping(value = "/SsDangerAreaInfo")
public class SsDangerAreaInfoController {

    @Autowired
    private SsDangerAreaInfoService ssDangerAreaInfoService;

    @RequestMapping(value =  "/list",method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SsDangerAreaInfoExportDto>> list(StQuery query){
        List<SsDangerAreaInfoExportDto> list = ssDangerAreaInfoService.list(query);
        return CommonResult.success(list);
    }


    @RequestMapping(value = "/save" , method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> save(@RequestBody SsDangerAreaInfoExportDto ssDangerAreaInfoExportDto){
        int count = ssDangerAreaInfoService.insert(ssDangerAreaInfoExportDto);
        return CommonResult.success(count);
    }

    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> delete(@RequestBody StQuery query){
        int count = ssDangerAreaInfoService.delete(query);
        return CommonResult.success(count);
    }

    @RequestMapping(value = "/updateById",method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> update(@RequestBody SsDangerAreaInfoExportDto ssDangerAreaInfoExportDto){
        int count = ssDangerAreaInfoService.update(ssDangerAreaInfoExportDto);
        return CommonResult.success(count);
    }

    @RequestMapping(value = "/deleteMultiple",method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> deleteMultiple(@RequestBody ArrayList<String> shIdList){
        try{
            int count = ssDangerAreaInfoService.deleteMultiple(shIdList);
            return CommonResult.success(count);
        }catch (Exception e){
            return CommonResult.failed();
        }
    }

    @RequestMapping(value = "/exportData")
    public void exportData(HttpServletResponse response, StQuery query){

        ssDangerAreaInfoService.exportData(response,query);
    }

    @RequestMapping(value = "/importData",method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Map<String, Object>> importData(@RequestPart("file") MultipartFile file) {

        Map<String, Object> msg = ssDangerAreaInfoService.importData(file);
        return CommonResult.success(msg);
    }
}
