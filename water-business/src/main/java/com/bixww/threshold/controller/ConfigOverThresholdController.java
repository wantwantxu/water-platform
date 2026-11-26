package com.bixww.threshold.controller;

import com.bixww.threshold.converter.OverThresholdConverter;
import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.threshold.service.SsConfigWarnService;
import com.bixww.threshold.vo.OverThresholdVO;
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
@RequestMapping("/ss/duty/config/overThreshold")
public class ConfigOverThresholdController {

    private static final Logger log = LoggerFactory.getLogger(ConfigOverThresholdController.class);
    @Autowired
    private SsConfigWarnService service;

    @GetMapping("/list")
    public CommonResult<List<OverThresholdVO>> list(ConfigWarnQuery configWarnQuery) {
        List<String> warnTypeList = WarnType.getBusinessCodes(WarnType.Type.ALL_OVER);
        OverThresholdConverter overThresholdConverter = new OverThresholdConverter();
        List<ConfigWarnDTO> list = service.listRelNotify(warnTypeList, configWarnQuery);
        return CommonResult.success(overThresholdConverter.convertToFrontVO(list));
    }

    @PostMapping("/save")
    public CommonResult<Integer> save(@RequestBody OverThresholdVO overThresholdVO) {
        OverThresholdConverter overThresholdConverter = new OverThresholdConverter();
        List<ConfigWarnDTO> list = overThresholdConverter.convertToEntities(overThresholdVO);
        try{
            return CommonResult.success(service.saveAll(list));
        }catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }

    @PostMapping("/saveBatch")
    public CommonResult<Integer> saveAll(@RequestBody List<OverThresholdVO> overThresholdVOList) {
        try {
            List<ConfigWarnDTO> saveAll = new ArrayList<>();
            for(OverThresholdVO overThresholdVO : overThresholdVOList) {
                OverThresholdConverter overThresholdConverter = new OverThresholdConverter();
                List<ConfigWarnDTO> dtoList = overThresholdConverter.convertToEntities(overThresholdVO);
                saveAll.addAll(dtoList);
            }
            return CommonResult.success(service.saveAll(saveAll));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }
    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody OverThresholdVO overThresholdVO) {
        OverThresholdConverter overThresholdConverter = new OverThresholdConverter();
        List<ConfigWarnDTO> list = overThresholdConverter.convertToEntities(overThresholdVO);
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
            return CommonResult.success(service.delete(stcd, WarnType.Type.ALL_OVER.getCodes()));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }

    @PostMapping("/updateStatus")
    public CommonResult<Integer> updateStatus(@RequestParam(name = "stcd") String stcd, @RequestParam(name = "status") int status) {
        try {
            return CommonResult.success(service.updateStatus(stcd, WarnType.Type.ALL_OVER.getCodes(), status));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }
}

