package com.bixww.threshold.controller;


import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.threshold.model.SsConfigWarn;
import com.bixww.threshold.service.SsConfigWarnService;
import com.bixww.threshold.vo.RainfallThresholdVO;
import com.bixww.threshold.converter.RainfallThresholdConverter;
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
@RequestMapping("/ss/duty/config/rainThreshold")
public class ConfigRainThresholdController {

    private static final Logger log = LoggerFactory.getLogger(ConfigRainThresholdController.class);
    @Autowired
    private SsConfigWarnService service;

    @GetMapping("/{id}")
    public SsConfigWarn getById(@PathVariable Integer id) {
        return service.getById(id);
    }

    @GetMapping("/list")
    public CommonResult<List<RainfallThresholdVO>> list(ConfigWarnQuery configWarnQuery) {
        RainfallThresholdConverter rainfallThresholdConverter = new RainfallThresholdConverter();
        List<ConfigWarnDTO> list = service.listRelNotify(WarnType.getBusinessCodes(WarnType.Type.ALL_RAIN), configWarnQuery);
        return CommonResult.success(rainfallThresholdConverter.convertToFrontVO(list));
    }

    @PostMapping("/saveBatch")
    public CommonResult<Integer> saveAll(@RequestBody List<RainfallThresholdVO> rainfallThresholdVOList) {
        try {
            List<ConfigWarnDTO> saveAll = new ArrayList<>();
            for(RainfallThresholdVO rainfallThresholdVO : rainfallThresholdVOList) {
                RainfallThresholdConverter rainfallThresholdConverter = new RainfallThresholdConverter();
                List<ConfigWarnDTO> dtoList = rainfallThresholdConverter.convertToEntities(rainfallThresholdVO);
                saveAll.addAll(dtoList);
            }
            return CommonResult.success(service.saveAll(saveAll));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }


    @PostMapping("/save")
    public CommonResult<Integer> save(@RequestBody RainfallThresholdVO rainfallThresholdVO) {
        RainfallThresholdConverter rainfallThresholdConverter = new RainfallThresholdConverter();
        List<ConfigWarnDTO> list = rainfallThresholdConverter.convertToEntities(rainfallThresholdVO);
        try {
            return CommonResult.success(service.saveAll(list));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }

    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody RainfallThresholdVO rainfallThresholdVO) {
        RainfallThresholdConverter rainfallThresholdConverter = new RainfallThresholdConverter();
        List<ConfigWarnDTO> list = rainfallThresholdConverter.convertToEntities(rainfallThresholdVO);
        try {
            return CommonResult.success(service.updateAll(list));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }

    @GetMapping("/delete")
    public CommonResult<Integer> delete(@RequestParam(name = "stcd") String stcd) {
        try {
            return CommonResult.success(service.delete(stcd, WarnType.Type.ALL_RAIN.getCodes()));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }

    @PostMapping("/updateStatus")
    public CommonResult<Integer> updateStatus(@RequestParam(name = "stcd") String stcd, @RequestParam(name = "status") int status) {
        try {
            return CommonResult.success(service.updateStatus(stcd, WarnType.Type.ALL_RAIN.getCodes(), status));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }
}

