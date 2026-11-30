package com.bixww.ss.controller;

import com.bixww.ss.dto.SsStcdFilesDto;
import com.bixww.ss.query.SsStcdFilesQuery;
import com.bixww.ss.service.SsStcdFilesService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.*;

@RestController
@RequestMapping("/ss/stcdFiles")
public class SsStcdFilesController {

    @Autowired
    private SsStcdFilesService service;

    @Value("${file.download.path}")
    private String downloadPath;


    /**
     * 条件查询
     *
     * @param query
     * @return
     */
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @ResponseBody
    private CommonResult<List<SsStcdFilesDto>> list(SsStcdFilesQuery query) {
        List<SsStcdFilesDto> list = service.list(query);
        return CommonResult.success(list);
    }

    /**
     * 添加
     *
     * @param ssStcdFilesDto
     * @return
     */
    @RequestMapping(value = "/insert", method = RequestMethod.POST)
    @ResponseBody
    private CommonResult<Integer> save(@RequestBody SsStcdFilesDto ssStcdFilesDto) {
        int count = service.save(ssStcdFilesDto);
        return CommonResult.success(count);
    }

    /**
     * 单个删除
     *
     * @param query
     * @return
     */
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    @ResponseBody
    private CommonResult<Integer> delete(@RequestBody SsStcdFilesQuery query) {
        int count = service.delete(query);
        return CommonResult.success(count);
    }

    /**
     * 修改
     *
     * @param ssStcdFilesDto
     * @return
     */
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    @ResponseBody
    private CommonResult<Integer> update(@RequestBody SsStcdFilesDto ssStcdFilesDto) {
        int count = service.update(ssStcdFilesDto);
        return CommonResult.success(count);
    }

    /**
     * 删除多项
     */
    @PostMapping("/deleteMultiple")
    @ResponseBody
    public CommonResult<Integer> deleteMultiple(@RequestBody List<Integer> idList) {
        try {
            return CommonResult.success(service.deleteMultiple(idList));
        } catch (Exception e) {
            return CommonResult.failed();
        }
    }

    /**
     * 附件上传
     *
     * @param file
     * @return
     */
    @RequestMapping(value = "/upload", method = RequestMethod.POST)
    @ApiOperation(value = "附件上传")
    @ResponseBody
    public CommonResult<Map<String, Object>> importData(@RequestPart("file") MultipartFile file) {
        if (file.isEmpty()) {
            return CommonResult.failed("文件为空");
        }
        File target = null;
        try {
            String originalName = file.getOriginalFilename();
            String safeName = originalName == null ? "" : new File(originalName).getName();
            safeName = safeName.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
            if (safeName.isEmpty() || ".".equals(safeName) || "..".equals(safeName)) {
                return CommonResult.failed("文件名非法");
            }
            String savedName = UUID.randomUUID().toString().replace("-", "") + "_" + safeName;

            File baseDir = new File(downloadPath).getCanonicalFile();
            File recordDir = new File(baseDir, "record").getCanonicalFile();
            if (!recordDir.getPath().startsWith(baseDir.getPath() + File.separator)) {
                return CommonResult.failed("文件保存目录非法");
            }
            target = new File(recordDir, savedName).getCanonicalFile();
            if (!target.getPath().startsWith(recordDir.getPath() + File.separator)) {
                return CommonResult.failed("文件名非法");
            }

            Files.createDirectories(recordDir.toPath());
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            Map<String, Object> importData = new HashMap<>();
            importData.put("filePath", "/record/" + savedName);
            return CommonResult.success(importData);
        } catch (IOException e) {
            if (target != null) {
                try {
                    Files.deleteIfExists(target.toPath());
                } catch (IOException ignored) {
                }
            }
            e.printStackTrace();
            return CommonResult.failed("文件保存失败");
        }
    }
}
