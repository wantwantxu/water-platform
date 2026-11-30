package com.bixww.iot.controller;

import com.bixww.iot.dto.SsIotThingModelDTO;
import com.bixww.iot.model.SsIotThingModel;
import com.bixww.iot.query.SsIotThingModelQuery;
import com.bixww.iot.service.SsIotThingModelService;
import com.bixww.common.vo.CommonResult;
import com.bixww.xcommon.vo.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

/**
 * 物模型管理接口。
 * <p>
 * 物联网「物模型」配置：定义设备产品的属性 / 事件 / 服务。
 * 管理端在 datahub-ui「物联网管理 → 物模型」界面维护。
 * </p>
 */
@Api("物模型管理")
@RestController
@RequestMapping("/ss/iotThingModel")
public class SsIotThingModelController {

    @Resource
    private SsIotThingModelService service;

    @ApiOperation("分页查询物模型列表")
    @GetMapping("/list")
    public CommonResult<IPage<SsIotThingModel>> list(SsIotThingModelQuery query) {
        return CommonResult.success(service.listPage(query));
    }

    @ApiOperation("查询全部物模型（不分页）")
    @GetMapping("/listAll")
    public CommonResult<List<SsIotThingModel>> listAll() {
        List<SsIotThingModel> list = service.listAll();
        return CommonResult.success(list);
    }

    @ApiOperation("新增物模型")
    @PostMapping("/save")
    @PreAuthorize("hasAuthority('iot:thingModel:add')")
    public CommonResult<Integer> save(@RequestBody SsIotThingModelQuery query) {
        return CommonResult.success(service.save(query));
    }

    @ApiOperation("修改物模型")
    @PostMapping("/update")
    @PreAuthorize("hasAuthority('iot:thingModel:edit')")
    public CommonResult<Integer> update(@RequestBody SsIotThingModelQuery query) {
        return CommonResult.success(service.update(query));
    }

    @ApiOperation("删除物模型（级联删除子表）")
    @PostMapping("/delete")
    @PreAuthorize("hasAuthority('iot:thingModel:delete')")
    public CommonResult<Integer> delete(@RequestBody SsIotThingModelQuery query) {
        BigDecimal id = query.getId();
        return CommonResult.success(service.delete(id));
    }

    @ApiOperation("批量删除物模型（级联删除子表）")
    @PostMapping("/deleteMultiple")
    @PreAuthorize("hasAuthority('iot:thingModel:delete')")
    public CommonResult<Integer> deleteMultiple(@RequestBody BigDecimal[] ids) {
        return CommonResult.success(service.deleteMultiple(ids));
    }

    @ApiOperation("查询物模型详情（主表 + 属性/事件/服务）")
    @GetMapping("/detail")
    public CommonResult<SsIotThingModelDTO> detail(@RequestParam("modelId") BigDecimal modelId) {
        SsIotThingModelDTO dto = service.getDetail(modelId);
        return CommonResult.success(dto);
    }

    @ApiOperation("整体保存物模型详情（主表更新 + 子表先删后插）")
    @PostMapping("/saveDetail")
    @PreAuthorize("hasAuthority('iot:thingModel:edit')")
    public CommonResult<Integer> saveDetail(@RequestBody SsIotThingModelDTO dto) {
        return CommonResult.success(service.saveDetail(dto));
    }
}
