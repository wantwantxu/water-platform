package com.bixww.forecast.api.controller;

import com.alibaba.excel.EasyExcel;
import com.bixww.forecast.api.model.SsFcstPeakLagTime;
import com.bixww.forecast.api.service.SsFcstPeakLagTimeService;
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
import java.util.List;

/**
 * 洪峰滞时表;(ss_fcst_peak_lag_time)表控制层
 * @date : 2025-9-1
 */
@Tag(name = "洪峰滞时表对象功能接口")
@RestController
@RequestMapping("/forecast/peakLagTime")
public class SsFcstPeakLagTimeController{
    @Autowired
    private SsFcstPeakLagTimeService service;

    @Operation(summary ="查询列表")
    @GetMapping("list")
    public CommonResult<List<SsFcstPeakLagTime>> list(@RequestParam String objectsId){
        return CommonResult.success(service.list(objectsId));
    }

    /**
     * 通过ID查询单条数据
     *
     * @param id 主键
     * @return 实例对象
     */
    @Operation(summary ="通过ID查询单条数据")
    @GetMapping("{id}")
    public CommonResult<SsFcstPeakLagTime> getById(Integer id){
        return CommonResult.success(service.getById(id));
    }

    /** 
     * 新增数据
     *
     * @param ssFcstPeakLagTime 实例对象
     * @return 实例对象
     */
    @Operation(summary ="新增数据")
    @PostMapping
    public CommonResult<SsFcstPeakLagTime> add(SsFcstPeakLagTime ssFcstPeakLagTime){
        return CommonResult.success(service.insert(ssFcstPeakLagTime));
    }
    
    /** 
     * 更新数据
     *
     * @param ssFcstPeakLagTime 实例对象
     * @return 实例对象
     */
    @Operation(summary ="更新数据")
    @PutMapping
    public CommonResult<SsFcstPeakLagTime> edit(SsFcstPeakLagTime ssFcstPeakLagTime){
        return CommonResult.success(service.update(ssFcstPeakLagTime));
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
        return CommonResult.success(service.deleteById(id));
    }

    @PostMapping("/import")
    public CommonResult<Integer> importExcel(@RequestParam String objectsId, @RequestParam("file") MultipartFile file) throws Exception {
        List<SsFcstPeakLagTime> list = ExcelImportUtil.importExcel(file.getInputStream(), SsFcstPeakLagTime.class);
        // 2. 批量保存到数据库
        if (!list.isEmpty()) {
            service.saveBatch(objectsId, list);
        }

        return CommonResult.success(list.size());
    }

    @GetMapping("/export")
    public void export(@RequestParam String objectsId, HttpServletResponse response) throws IOException {
        // 查询数据库数据
        List<SsFcstPeakLagTime> list = service.list(objectsId);

        // 设置响应头信息
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        // 解决中文文件名乱码问题
        String fileName = URLEncoder.encode("单位线").replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        // 使用 EasyExcel 写出到响应流
        EasyExcel.write(response.getOutputStream(), SsFcstPeakLagTime.class)
                .sheet("单位线")
                .doWrite(list);
    }

}