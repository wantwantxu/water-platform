package com.bixww.auth.sys.controller;

import com.bixww.auth.sys.dto.SysDataPolicyDto;
import com.bixww.auth.sys.dto.PolicyPreviewResult;
import com.bixww.auth.sys.model.SysDataPolicy;
import com.bixww.auth.sys.query.SysDataPolicyQuery;
import com.bixww.auth.sys.service.SysDataPolicyService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ABAC数据访问策略Controller
 */
@RestController
@Api(tags = "SysDataPolicyController", description = "数据访问策略管理")
@RequestMapping(value = "/sysDataPolicy")
public class SysDataPolicyController {

    @Autowired
    private SysDataPolicyService sysDataPolicyService;

    @ApiOperation("策略列表查询")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SysDataPolicyDto>> list(SysDataPolicyQuery query) {
        List<SysDataPolicyDto> list = sysDataPolicyService.list(query);
        return CommonResult.success(list);
    }

    @ApiOperation("根据ID查询策略详情")
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<SysDataPolicy> getById(@PathVariable String id) {
        SysDataPolicy policy = sysDataPolicyService.getById(id);
        if (policy == null) {
            return CommonResult.failed("策略不存在");
        }
        return CommonResult.success(policy);
    }

    @ApiOperation("根据角色ID查询策略列表")
    @RequestMapping(value = "/listByRole/{roleId}", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SysDataPolicy>> listByRoleId(@PathVariable String roleId) {
        List<SysDataPolicy> list = sysDataPolicyService.listByRoleId(roleId);
        return CommonResult.success(list);
    }

    @ApiOperation("新增策略")
    @RequestMapping(value = "/save", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> save(@RequestBody SysDataPolicyDto dto) {
        int count = sysDataPolicyService.insert(dto);
        return CommonResult.success(count);
    }

    @ApiOperation("更新策略")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> update(@RequestBody SysDataPolicyDto dto) {
        int count = sysDataPolicyService.update(dto);
        return CommonResult.success(count);
    }

    @ApiOperation("删除策略")
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> delete(@RequestBody SysDataPolicyQuery query) {
        String id = query.getId();
        if (id == null || id.isEmpty()) {
            id = query.getName();
        }
        int count = sysDataPolicyService.delete(id);
        return CommonResult.success(count);
    }

    @ApiOperation("预览策略表达式匹配的站点")
    @RequestMapping(value = "/preview", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<PolicyPreviewResult> preview(@RequestParam String expression,
                                @RequestParam(defaultValue = "100") int limit) {
        PolicyPreviewResult result = sysDataPolicyService.previewExpression(expression, limit);
        return CommonResult.success(result);
    }

    @ApiOperation("预览角色关联的所有策略求值结果")
    @RequestMapping(value = "/previewByRole/{roleId}", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<PolicyPreviewResult> previewByRole(@PathVariable String roleId,
                                      @RequestParam(defaultValue = "100") int limit) {
        PolicyPreviewResult result = sysDataPolicyService.previewByRoleId(roleId, limit);
        return CommonResult.success(result);
    }
}
