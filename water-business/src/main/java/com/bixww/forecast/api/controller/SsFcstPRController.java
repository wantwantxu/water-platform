package com.bixww.forecast.api.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.WriteTable;
import com.bixww.forecast.api.dto.PRMatrixDTO;
import com.bixww.forecast.api.dto.SsFcstPRDTO;
import com.bixww.forecast.api.model.SsFcstPR;
import com.bixww.forecast.api.service.SsFcstPRService;
import com.bixww.forecast.api.utils.FcstPRExcelImportUtil;
import com.bixww.common.vo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 单位线表;(ss_fcst_pr)表控制层
 * @date : 2025-9-1
 */
@Tag(name = "单位线表对象功能接口")
@RestController
@RequestMapping("/forecast/pr")
public class SsFcstPRController {
    @Autowired
    private SsFcstPRService ssFcstPRService;

    @Operation(summary ="查询列表")
    @GetMapping("list")
    public CommonResult<List<SsFcstPR>> list(@RequestParam String objectsId){
        return CommonResult.success(ssFcstPRService.list(objectsId));
    }

    @Operation(summary ="得到降雨径流矩阵")
    @GetMapping("getMatrix")
    public CommonResult<PRMatrixDTO> getMatrix(@RequestParam String objectsId){
        return CommonResult.success(ssFcstPRService.getMatrix(objectsId));
    }

    /** 
     * 通过ID查询单条数据 
     *
     * @param id 主键
     * @return 实例对象
     */
    @Operation(summary ="通过ID查询单条数据")
    @GetMapping("{id}")
    public CommonResult<SsFcstPRDTO> queryById(Integer id){
        return CommonResult.success(ssFcstPRService.getById(id));
    }
    
    /**
     * 新增数据
     *
     * @param ssFcstPRDTO 实例对象
     * @return 实例对象
     */
    @Operation(summary ="新增数据")
    @PostMapping
    public CommonResult<SsFcstPRDTO> save(SsFcstPRDTO ssFcstPRDTO){
        return CommonResult.success(ssFcstPRService.save(ssFcstPRDTO));
    }
    
    /** 
     * 更新数据
     *
     * @param ssFcstPRDTO 实例对象
     * @return 实例对象
     */
    @Operation(summary ="更新数据")
    @PutMapping
    public CommonResult<SsFcstPRDTO> update(SsFcstPRDTO ssFcstPRDTO){
        return CommonResult.success(ssFcstPRService.update(ssFcstPRDTO));
    }
    
    /** 
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    @Operation(summary ="通过主键删除数据")
    @DeleteMapping
    public CommonResult<Integer> deleteById(Integer id){
        return CommonResult.success(ssFcstPRService.deleteById(id));
    }



    @PostMapping("/import")
    public CommonResult<Integer> importExcel(@RequestPart("file") MultipartFile file,
                            @RequestParam String objectsId) {
        try (InputStream in = file.getInputStream()) {
            List<SsFcstPR> list = FcstPRExcelImportUtil.parsePRSheet(in, objectsId);
            int result = ssFcstPRService.insertBatch(objectsId, list); // 批量保存（MyBatis Plus）
            return CommonResult.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return CommonResult.failed("导入失败: " + e.getMessage());
        }
    }

    @GetMapping("/export")
    public void export(@RequestParam String objectsId, HttpServletResponse response) throws IOException {
        // 1️⃣ 获取矩阵数据
        PRMatrixDTO prMatrixDTO = ssFcstPRService.getMatrix(objectsId);
        // 2️⃣ 设置响应头
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("雨量-径流关系矩阵", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");

        // 3️⃣ 构建 EasyExcel 写出
        ExcelWriter writer = null;
        try {
            writer = EasyExcel.write(response.getOutputStream()).build();
            WriteSheet sheet = EasyExcel.writerSheet("矩阵数据").build();

            // 表头：List<List<String>> 格式
            List<List<String>> head = prMatrixDTO.getColumns().stream()
                    .map(Collections::singletonList)
                    .collect(Collectors.toList());

            // 数据行：List<List<Object>>
            List<List<Object>> data = prMatrixDTO.getData().stream()
                    .map(row -> prMatrixDTO.getColumns().stream()
                            .map(row::get)
                            .collect(Collectors.toList()))
                    .collect(Collectors.toList());

            WriteTable table = EasyExcel.writerTable(0).head(head).needHead(true).build();
            writer.write(data, sheet, table);

        } finally {
            if (writer != null) {
                writer.finish();
            }
        }
    }

}