package com.bixww.forecast.api.controller;

import com.alibaba.excel.EasyExcel;
import com.bixww.forecast.api.model.SsFcstUnitHydrograph;
import com.bixww.forecast.api.service.SsFcstUnitHydrographService;
import com.bixww.forecast.api.utils.ExcelImportUtil;
import com.bixww.common.vo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 单位线表;(ss_fcst_unit_hydrograph)表控制层
 * @date : 2025-9-1
 */
@Tag(name = "单位线表对象功能接口")
@RestController
@RequestMapping("/forecast/unitHydrograph")
public class SsFcstUnitHydrographController{
    @Autowired
    private SsFcstUnitHydrographService ssFcstUnitHydrographService;

    @Operation(summary ="查询列表")
    @GetMapping("list")
    public CommonResult<List<SsFcstUnitHydrograph>> list(@RequestParam String objectsId){
        return CommonResult.success(ssFcstUnitHydrographService.list(objectsId));
    }

    /** 
     * 通过ID查询单条数据 
     *
     * @param id 主键
     * @return 实例对象
     */
    @Operation(summary ="通过ID查询单条数据")
    @GetMapping("{id}")
    public CommonResult<SsFcstUnitHydrograph> queryById(Integer id){
        return CommonResult.success(ssFcstUnitHydrographService.getById(id));
    }
    
    /**
     * 新增数据
     *
     * @param ssFcstUnitHydrograph 实例对象
     * @return 实例对象
     */
    @Operation(summary ="新增数据")
    @PostMapping
    public CommonResult<SsFcstUnitHydrograph> add(SsFcstUnitHydrograph ssFcstUnitHydrograph){
        return CommonResult.success(ssFcstUnitHydrographService.insert(ssFcstUnitHydrograph));
    }
    
    /** 
     * 更新数据
     *
     * @param ssFcstUnitHydrograph 实例对象
     * @return 实例对象
     */
    @Operation(summary ="更新数据")
    @PutMapping
    public CommonResult<SsFcstUnitHydrograph> edit(SsFcstUnitHydrograph ssFcstUnitHydrograph){
        return CommonResult.success(ssFcstUnitHydrographService.update(ssFcstUnitHydrograph));
    }
    
    /** 
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    @Operation(summary ="通过主键删除数据")
    @DeleteMapping
    public CommonResult<Boolean> deleteById(Integer id){
        return CommonResult.success(ssFcstUnitHydrographService.deleteById(id));
    }


    @PostMapping("/import")
    public CommonResult<Integer> importExcel(@RequestParam("file") MultipartFile file, @RequestParam(value = "objectsId", required = false) String objectsId) throws Exception {
        List<SsFcstUnitHydrograph> list = ExcelImportUtil.importExcel(file.getInputStream(), SsFcstUnitHydrograph.class);
        // 2. 批量保存到数据库
        if (!list.isEmpty()) {
            ssFcstUnitHydrographService.saveBatch(objectsId, list);
        }
        return CommonResult.success(list.size());
    }

    @GetMapping("/export")
    public void export(@RequestParam String objectsId, HttpServletResponse response) throws IOException {
        // 查询数据库数据
        List<SsFcstUnitHydrograph> list = ssFcstUnitHydrographService.list(objectsId);

        // 设置响应头信息
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        // 解决中文文件名乱码问题
        String fileName = URLEncoder.encode("单位线").replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        // 使用 EasyExcel 写出到响应流
        EasyExcel.write(response.getOutputStream(), SsFcstUnitHydrograph.class)
                .sheet("单位线")
                .doWrite(list);
    }

}