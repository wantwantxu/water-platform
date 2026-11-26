package com.bixww.threshold.controller;

import com.bixww.threshold.converter.VoltageThresholdConverter;
import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.threshold.model.SsConfigWarn;
import com.bixww.threshold.service.SsConfigWarnService;
import com.bixww.threshold.vo.VoltageThresholdVO;
import com.bixww.duty.config.WarnType;
import com.bixww.duty.query.ConfigWarnQuery;
import com.bixww.xcommon.vo.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/ss/duty/config/voltageThreshold")
public class ConfigVoltageThresholdController {

    private static final Logger log = LoggerFactory.getLogger(ConfigVoltageThresholdController.class);
    @Autowired
    private SsConfigWarnService service;

    @GetMapping("/{id}")
    public SsConfigWarn getById(@PathVariable Integer id) {
        return service.getById(id);
    }

    @GetMapping("/list")
    public CommonResult<List<VoltageThresholdVO>> list(ConfigWarnQuery configWarnQuery) {
        List<String> warnTypeList = new ArrayList<>();
        warnTypeList.add(WarnType.Type.LOW_VOLTAGE.getCode());
        VoltageThresholdConverter voltageThresholdConverter = new VoltageThresholdConverter();
        List<ConfigWarnDTO> list = service.listRelNotify(warnTypeList, configWarnQuery);
        return CommonResult.success(voltageThresholdConverter.convertToFrontVO(list));
    }

    @PostMapping("/save")
    public CommonResult<Integer> save(@RequestBody VoltageThresholdVO voltageThresholdVO) {
        VoltageThresholdConverter voltageThresholdConverter = new VoltageThresholdConverter();
        List<ConfigWarnDTO> list = voltageThresholdConverter.convertToEntities(voltageThresholdVO);
        try{
            return CommonResult.success(service.saveAll(list));
        }catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }

    @PostMapping("/saveBatch")
    public CommonResult<Integer> saveAll(@RequestBody List<VoltageThresholdVO> voltageThresholdVOList) {
        try {
            List<ConfigWarnDTO> saveAll = new ArrayList<>();
            for(VoltageThresholdVO voltageThresholdVO : voltageThresholdVOList) {
                VoltageThresholdConverter voltageThresholdConverter = new VoltageThresholdConverter();
                List<ConfigWarnDTO> dtoList = voltageThresholdConverter.convertToEntities(voltageThresholdVO);
                saveAll.addAll(dtoList);
            }
            return CommonResult.success(service.saveAll(saveAll));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }
    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody VoltageThresholdVO voltageThresholdVO) {
        VoltageThresholdConverter voltageThresholdConverter = new VoltageThresholdConverter();
        List<ConfigWarnDTO> list = voltageThresholdConverter.convertToEntities(voltageThresholdVO);
        try{
            return CommonResult.success(service.updateAll(list));
        }catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }

    @GetMapping("/delete")
    public CommonResult<Integer> delete(@RequestParam(name = "stcd") String stcd) {
        try {
            return CommonResult.success(service.delete(stcd, WarnType.Type.LOW_VOLTAGE.getCodes()));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }

    @PostMapping("/updateStatus")
    public CommonResult<Integer> updateStatus(@RequestParam(name = "stcd") String stcd, @RequestParam(name = "status") int status) {
        try {
            return CommonResult.success(service.updateStatus(stcd, WarnType.Type.LOW_VOLTAGE.getCodes(), status));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }
}

