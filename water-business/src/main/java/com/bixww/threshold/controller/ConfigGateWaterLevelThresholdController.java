package com.bixww.threshold.controller;

import com.bixww.threshold.converter.GateWaterLevelThresholdConverter;
import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.threshold.model.SsConfigWarn;
import com.bixww.threshold.service.SsConfigWarnService;
import com.bixww.threshold.vo.GateWaterLevelThresholdVO;
import com.bixww.duty.query.ConfigWarnQuery;
import com.bixww.xcommon.constants.WarnTypeEnum;
import com.bixww.xcommon.vo.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * 水情水位超阈值配置（闸门闸前/闸后 + 渠道旁单水位）
 */
@RestController
@RequestMapping("/ss/duty/config/gateWaterLevelThreshold")
public class ConfigGateWaterLevelThresholdController {

    private static final Logger log = LoggerFactory.getLogger(ConfigGateWaterLevelThresholdController.class);

    @Autowired
    private SsConfigWarnService service;

    private List<String> allWarnTypes() {
        List<String> warnTypeList = new ArrayList<>();
        warnTypeList.add(WarnTypeEnum.Type.GATE_WATER_LEVEL_FRONT_OVER_THRESHOLD.getCode());
        warnTypeList.add(WarnTypeEnum.Type.GATE_WATER_LEVEL_BACK_OVER_THRESHOLD.getCode());
        // 渠道旁水位站（无闸前/闸后）
        warnTypeList.add(WarnTypeEnum.Type.WATER_OVER.getCode());
        return warnTypeList;
    }

    @GetMapping("/{id}")
    public SsConfigWarn getById(@PathVariable Integer id) {
        return service.getById(id);
    }

    @GetMapping("/list")
    public CommonResult<List<GateWaterLevelThresholdVO>> list(ConfigWarnQuery configWarnQuery) {
        GateWaterLevelThresholdConverter converter = new GateWaterLevelThresholdConverter();
        List<ConfigWarnDTO> list = service.listRelNotify(allWarnTypes(), configWarnQuery);
        return CommonResult.success(converter.convertToFrontVO(list));
    }

    @PostMapping("/save")
    public CommonResult<Integer> save(@RequestBody GateWaterLevelThresholdVO vo) {
        GateWaterLevelThresholdConverter converter = new GateWaterLevelThresholdConverter();
        List<ConfigWarnDTO> list = converter.convertToEntities(vo);
        try {
            // 保存前清理该站旧的闸门/渠道水位配置，避免类型切换残留
            int count = service.delete(vo.getStcd(), allWarnTypes());
            count += service.saveAll(list);
            return CommonResult.success(count);
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed(e.getMessage());
        }
    }

    @PostMapping("/saveBatch")
    public CommonResult<Integer> saveAll(@RequestBody List<GateWaterLevelThresholdVO> voList) {
        try {
            int count = 0;
            List<ConfigWarnDTO> saveAll = new ArrayList<>();
            for (GateWaterLevelThresholdVO vo : voList) {
                GateWaterLevelThresholdConverter converter = new GateWaterLevelThresholdConverter();
                count += service.delete(vo.getStcd(), allWarnTypes());
                saveAll.addAll(converter.convertToEntities(vo));
            }
            count += service.saveAll(saveAll);
            return CommonResult.success(count);
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed(e.getMessage());
        }
    }

    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody GateWaterLevelThresholdVO vo) {
        GateWaterLevelThresholdConverter converter = new GateWaterLevelThresholdConverter();
        List<ConfigWarnDTO> list = converter.convertToEntities(vo);
        try {
            int count = service.delete(vo.getStcd(), allWarnTypes());
            count += service.saveAll(list);
            return CommonResult.success(count);
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed(e.getMessage());
        }
    }

    @GetMapping("/delete")
    public CommonResult<Integer> delete(@RequestParam(name = "stcd") String stcd) {
        try {
            return CommonResult.success(service.delete(stcd, allWarnTypes()));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed(e.getMessage());
        }
    }

    @PostMapping("/updateStatus")
    public CommonResult<Integer> updateStatus(@RequestParam(name = "stcd") String stcd,
                                     @RequestParam(name = "status") int status) {
        try {
            return CommonResult.success(service.updateStatus(stcd, allWarnTypes(), status));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed(e.getMessage());
        }
    }
}
