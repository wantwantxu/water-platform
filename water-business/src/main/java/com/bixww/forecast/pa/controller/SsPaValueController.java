package com.bixww.forecast.pa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bixww.forecast.pa.dto.SsPaValueDTO;
import com.bixww.forecast.pa.query.SsPaValueQuery;
import com.bixww.forecast.pa.service.SsPaValueService;
import com.bixww.common.vo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.PageImpl;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import java.util.List;

/**
 * 计算后的前期影响雨量结果;(ss_pa_value)表控制层
 * @date : 2025-11-5
 */
@Tag(name = "计算后的前期影响雨量结果控制层接口")
@RestController
@RequestMapping("/forecast/pa/value")
public class SsPaValueController{
    @Autowired
    private SsPaValueService ssPaValueService;
    
    /**
     * 通过ID查询单条数据
     *
     * @param id 主键
     * @return 实例对象
     */
    @Operation(summary = "通过ID查询单个对象")
    @Parameter(name = "id", description = "")
    @GetMapping("/byId/{id}")
    public CommonResult<SsPaValueDTO> queryById(@PathVariable("id") int id){
        return CommonResult.success(ssPaValueService.getById(id));
    }

    @Operation(summary = "条件查询，不分页")
    @PostMapping("/list")
    public CommonResult<List<SsPaValueDTO>> list(SsPaValueQuery query){
        return CommonResult.success(ssPaValueService.list(query));
    }
    /** 
     * 分页查询
     *
     * @param ssPaValue 筛选条件
     * @param pageRequest 分页对象
     * @return 查询结果
     */
    @Operation(summary = "分页查询")
    @PostMapping("/listPage")
    public CommonResult<PageImpl<SsPaValueDTO>> listPage(@RequestBody SsPaValueDTO ssPaValue, PageRequest pageRequest){
        //1.分页参数
        long current = pageRequest.getPageNumber();
        long size = pageRequest.getPageSize();
        //2.分页查询
        /*把Mybatis的分页对象做封装转换，MP的分页对象上有一些SQL敏感信息，还是通过spring的分页模型来封装数据吧*/
        Page<SsPaValueDTO> pageResult = ssPaValueService.listPage(ssPaValue, current,size);
        //3. 分页结果组装
        List<SsPaValueDTO> dataList = pageResult.getRecords();
        long total = pageResult.getTotal();
        PageImpl<SsPaValueDTO> retPage = new PageImpl<>(dataList,pageRequest,total);
        return CommonResult.success(retPage);
    }
    
    /** 
     * 新增数据
     *
     * @param ssPaValue 实例对象
     * @return 实例对象
     */
    @Operation(summary = "新增数据")
    @PostMapping("/add")
    public CommonResult<SsPaValueDTO> add(@RequestBody SsPaValueDTO ssPaValue){
        return CommonResult.success(ssPaValueService.insert(ssPaValue));
    }
    
    /** 
     * 更新数据
     *
     * @param ssPaValue 实例对象
     * @return 实例对象
     */
    @Operation(summary = "更新数据")
    @PutMapping("/update")
    public CommonResult<SsPaValueDTO> update(@RequestBody SsPaValueDTO ssPaValue){
        return CommonResult.success(ssPaValueService.update(ssPaValue));
    }
    
    /** 
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    @Operation(summary = "通过ID删除对象")
    @Parameter(name = "id", description = "")
    @DeleteMapping("/byId/{id}")
    public CommonResult<Integer> deleteById(@PathVariable("id") int id){
        return CommonResult.success(ssPaValueService.deleteById(id));
    }
}