package com.bixww.notify.notifyRule.controller;

import com.bixww.notify.notifyRule.dto.ConfigNotifyRuleAndRouteDTO;
import com.bixww.notify.notifyRule.model.SsConfigNotifyRule;
import com.bixww.notify.notifyRule.service.SsConfigNotifyRuleService;
import com.bixww.notify.notifyRule.vo.ConfigNotifyRuleVO;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

 /**
 * 通知规则主表;(ss_config_notify_rule)表控制层
 * @date : 2025-6-6
 */
@Api(tags = "通知规则主表对象功能接口")
@RestController
@RequestMapping("/ss/notify/rule")
public class SsConfigNotifyRuleController{
    @Autowired
    private SsConfigNotifyRuleService ssConfigNotifyRuleService;

     /**
      * 查询列表
      *
      * @return 实例对象
      */
     @ApiOperation("查询可用的通用规则列表")
     @GetMapping("/listEnable")
     public CommonResult<List<SsConfigNotifyRule>> listEnable(){
         return CommonResult.success(ssConfigNotifyRuleService.listEnable());
     }

     /**
      * 通过ID查询单条数据
      *
      * @return 实例对象
      */
     @ApiOperation("通过ID查询单条数据")
     @GetMapping("/listRelRoute")
     public CommonResult<List<ConfigNotifyRuleAndRouteDTO>> listRelRoute(){
         return CommonResult.success(ssConfigNotifyRuleService.listRelRoute());
     }
    
    /** 
     * 通过ID查询单条数据 
     *
     * @param id 主键
     * @return 实例对象
     */
    @ApiOperation("通过ID查询单条数据")
    @GetMapping("{id}")
     public CommonResult<SsConfigNotifyRule> getById(Integer id){
        return CommonResult.success(ssConfigNotifyRuleService.getById(id));
    }

    /** 
     * 新增数据
     *
     * @param configNotifyRuleVO 实例对象
     * @return 实例对象
     */
    @ApiOperation("新增数据")
    @PostMapping("/save")
    public CommonResult<Integer> save(@RequestBody ConfigNotifyRuleVO configNotifyRuleVO){
        return CommonResult.success(ssConfigNotifyRuleService.save(configNotifyRuleVO));
    }
    
    /** 
     * 更新数据
     *
     * @param ssConfigNotifyRuleVO 实例对象
     * @return 实例对象
     */
    @ApiOperation("更新数据")
    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody ConfigNotifyRuleVO ssConfigNotifyRuleVO){
        return CommonResult.success(ssConfigNotifyRuleService.update(ssConfigNotifyRuleVO));
    }
    
    /** 
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    @ApiOperation("通过主键删除数据")
    @GetMapping("/delete")
    public CommonResult<Integer> deleteById(@RequestParam(name = "id") Integer id){
        return CommonResult.success(ssConfigNotifyRuleService.deleteById(id));
    }
}