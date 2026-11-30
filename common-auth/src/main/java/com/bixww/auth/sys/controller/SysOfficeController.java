package com.bixww.auth.sys.controller;

import com.alibaba.excel.EasyExcel;
import com.bixww.auth.sys.config.ExcelListener;
import com.bixww.auth.sys.dto.SysOfficeDto;
import com.bixww.auth.sys.model.SysOffice;
import com.bixww.auth.sys.query.SysOfficeQuery;
import com.bixww.auth.sys.service.SysOfficeService;
import com.bixww.xcommon.util.StringUtils;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

@Controller
@Api(tags = "sysOffice", description = "单位")
@RequestMapping(value = "/sysOffice")
public class SysOfficeController {

    @Autowired
    private SysOfficeService sysOfficeService;

    @ApiOperation("单位分页查询")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SysOffice>> list(SysOfficeQuery query) {
        List<SysOffice> list = sysOfficeService.list(query);
        return CommonResult.success(list);
    }
    /**
     * 新增
     *
     * @author water-platform
     * @date 2020/04/20
     **/
    @ApiOperation("单位新增")
    @RequestMapping(value = "/save", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> save(@RequestBody SysOfficeDto sysOfficeDto) {
        int count = sysOfficeService.insertSysOffice(sysOfficeDto);
        return CommonResult.success(count);
    }

    /**
     * 刪除
     *
     * @author water-platform
     * @date 2020/04/20
     **/
    @ApiOperation("单位删除")
    @RequestMapping("/delete")
    @ResponseBody
    public CommonResult<Integer> delete(@RequestBody SysOfficeQuery query) {
        int count = sysOfficeService.delete(query);
        return CommonResult.success(count);
    }

    /**
     * 删除多项
     */
    @PostMapping("/deleteMultiple")
    @ApiOperation(value = "批量删除")
    @ResponseBody
    public CommonResult<Integer> deleteMultiple(@RequestBody ArrayList<String> officeList){
        try {
            return CommonResult.success(sysOfficeService.deleteMultiple(officeList));
        } catch (Exception e) {
            return CommonResult.failed();
        }
    }

    /**
     * 更新
     *
     * @author water-platform
     * @date 2020/04/20
     **/
    @ApiOperation("单位修改")
    @RequestMapping("/update")
    @ResponseBody
    public CommonResult<Integer> update(@RequestBody SysOfficeDto sysOfficeDto) {
        int count = sysOfficeService.update(sysOfficeDto);
        return CommonResult.success(count);
    }

    @ApiOperation("导入单位信息")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    @ResponseBody
    @Transactional
    public CommonResult<Object> importExcel(MultipartFile file) throws IOException {
        ExcelListener<SysOfficeDto> listener = new ExcelListener<>();
        EasyExcel.read(file.getInputStream(), SysOfficeDto.class, listener).sheet().doRead();
        List<SysOfficeDto> offices = listener.getDatas();
        if (offices.isEmpty()) {
            return CommonResult.failed("导入文件中没有单位数据");
        }
        for (SysOfficeDto office : offices) {
            if (office == null || StringUtils.isBlank(office.getId()) || StringUtils.isBlank(office.getName())) {
                return CommonResult.failed("单位ID和名称不能为空");
            }
        }
        int count = 0;
        for (SysOfficeDto office : offices) {
            count += sysOfficeService.insertSysOffice(office);
        }
        return CommonResult.success(count);
    }

    @ApiOperation("导出单位数据")
    @RequestMapping(value = "/exportExcel", method = RequestMethod.POST)
    @ResponseBody
    public void exportExcel(HttpServletResponse response,SysOfficeDto sysOfficeDto) throws IOException {
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");

        String fileName = URLEncoder.encode("单位数据","UTF-8")
                .replaceAll("\\+", "%20");

        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(),SysOfficeDto.class)
                .sheet("单位数据")
                .doWrite(sysOfficeService.listOfficeData());
    }
}
