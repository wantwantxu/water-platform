package com.bixww.threshold.controller;

import com.bixww.threshold.converter.RiseThresholdConverter;
import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.threshold.model.SsConfigWarn;
import com.bixww.threshold.service.SsConfigWarnService;
import com.bixww.threshold.vo.RiseThresholdVO;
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
@RequestMapping("/ss/duty/config/riseThreshold")
public class ConfigRiseThresholdController {

    private static final Logger log = LoggerFactory.getLogger(ConfigRiseThresholdController.class);
    @Autowired
    private SsConfigWarnService service;
    @GetMapping("/{id}")
    public SsConfigWarn getById(@PathVariable Integer id) {
        return service.getById(id);
    }

    @GetMapping("/list")
    public CommonResult<List<RiseThresholdVO>> list(ConfigWarnQuery configWarnQuery) {
        RiseThresholdConverter riseThresholdConverter = new RiseThresholdConverter();
        List<ConfigWarnDTO> list = service.listRelNotify(WarnType.getBusinessCodes(WarnType.Type.ALL_RISES), configWarnQuery);
        return CommonResult.success(riseThresholdConverter.convertToFrontVO(list));
    }

    @PostMapping("/save")
    public CommonResult<Integer> save(@RequestBody RiseThresholdVO riseThresholdVO) {
        RiseThresholdConverter riseThresholdConverter = new RiseThresholdConverter();
        List<ConfigWarnDTO> list = riseThresholdConverter.convertToEntities(riseThresholdVO);
        try{
            return CommonResult.success(service.saveAll(list));
        }catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }

    @PostMapping("/saveBatch")
    public CommonResult<Integer> saveAll(@RequestBody List<RiseThresholdVO> rainfallThresholdVOList) {
        try {
            List<ConfigWarnDTO> saveAll = new ArrayList<>();
            for(RiseThresholdVO riseThresholdVO : rainfallThresholdVOList) {
                RiseThresholdConverter riseThresholdConverter = new RiseThresholdConverter();
                List<ConfigWarnDTO> dtoList = riseThresholdConverter.convertToEntities(riseThresholdVO);
                saveAll.addAll(dtoList);
            }
            return CommonResult.success(service.saveAll(saveAll));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }

    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody RiseThresholdVO riseThresholdVO) {
        RiseThresholdConverter riseThresholdConverter = new RiseThresholdConverter();
        List<ConfigWarnDTO> list = riseThresholdConverter.convertToEntities(riseThresholdVO);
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
            return CommonResult.success(service.delete(stcd, WarnType.Type.ALL_RISES.getCodes()));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }

    @PostMapping("/updateStatus")
    public CommonResult<Integer> updateStatus(@RequestParam(name = "stcd") String stcd, @RequestParam(name = "status") int status) {
        try {
            return CommonResult.success(service.updateStatus(stcd, WarnType.Type.ALL_RISES.getCodes(), status));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }
}

