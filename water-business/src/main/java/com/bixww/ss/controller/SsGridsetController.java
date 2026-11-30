package com.bixww.ss.controller;

import com.alibaba.excel.EasyExcel;
import com.bixww.ss.model.SsGridset;
import com.bixww.ss.query.SsGridsetQuery;
import com.bixww.ss.service.SsGridsetService;
import com.bixww.xcommon.util.DateUtils;
import com.bixww.common.util.JsonUtils;
import com.bixww.xcommon.util.StringUtils;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.*;

@Controller
@Api(tags = "gridset", description = "gridset文件")
@RequestMapping(value = "/gridset")
public class SsGridsetController {
    @Autowired
    private SsGridsetService ssGridsetService;


    @ApiOperation("得到最新的NC文件时间")
    @RequestMapping(value = "/getNewTm")
    @ResponseBody
    public CommonResult<String> getNewTm(SsGridsetQuery query) {
        return CommonResult.success(ssGridsetService.getNewTm());
    }

    @ApiOperation("NC文件列表")
    @RequestMapping(value = "/list")
    @ResponseBody
    public CommonResult<Map<String, Object>> list(SsGridsetQuery query) {
        String tm = ssGridsetService.getNewTm();
        query.setTm(tm);
        Map<String, Object> map = new HashMap<>();
        List<Map<String, String>> list = ssGridsetService.list(query);
        map.put("data", list);
        map.put("tm", tm);
        return CommonResult.success(map);
    }

    @ApiOperation("上传")
    @RequestMapping(value = "/upload")
    @ResponseBody
    public CommonResult<String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return CommonResult.failed("文件为空");
        }
        String originalName = file.getOriginalFilename();
        String safeName = originalName == null ? "" : new File(originalName).getName();
        safeName = safeName.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
        if (safeName.isEmpty() || ".".equals(safeName) || "..".equals(safeName)) {
            return CommonResult.failed("文件名非法");
        }
        File uploadDir = new File("upload/").getCanonicalFile();
        File dest = new File(uploadDir, safeName).getCanonicalFile();
        if (!dest.getPath().startsWith(uploadDir.getPath() + File.separator)) {
            return CommonResult.failed("文件名非法");
        }
        if (!uploadDir.exists() && !uploadDir.mkdirs()) {
            return CommonResult.failed("创建上传目录失败");
        }
        file.transferTo(dest);
        boolean success = ssGridsetService.read(dest.getAbsolutePath());
        if (success) {
            return CommonResult.success("操作成功！");
        }
        return CommonResult.failed("操作失败！");
    }

    @ApiOperation("NC文件LON列表")
    @RequestMapping(value = "/listLon")
    @ResponseBody
    public CommonResult<List<String>> listLon(SsGridsetQuery query) {
        List<String> list = ssGridsetService.listLon(query);
        return CommonResult.success(list);
    }

    @ApiOperation("NC文件日累积")
    @RequestMapping(value = "/listSum")
    @ResponseBody
    public CommonResult<List<SsGridset>> listSum(SsGridsetQuery gridsetQuery) {
        List<SsGridset> list = ssGridsetService.listSum(gridsetQuery);
        return CommonResult.success(list);
    }



    public void export(SsGridsetQuery query, HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.ms-excel");
        //response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("NC", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        List<Map<String, String>> list = ssGridsetService.list(query);
        List<List<String>> head = new ArrayList<>();
        List<List<Object>> data = new ArrayList<List<Object>>();
        for (Map<String, String> map : list) {
            for (Map.Entry<String, String> entry : map.entrySet()) {
                List headList = new ArrayList<>();
                List<Object> dataList = new ArrayList<>();
                headList.add(entry.getKey());
                dataList.add(entry.getValue());
                head.add(headList);
            }
        }
        EasyExcel.write(response.getOutputStream()).head(head).sheet("nc").doWrite(data);
    }
}
