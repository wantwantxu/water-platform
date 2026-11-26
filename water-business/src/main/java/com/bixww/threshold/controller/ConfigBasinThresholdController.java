package com.bixww.threshold.controller;


import com.bixww.threshold.converter.BasinThresholdConverter;
import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.threshold.model.SsConfigWarn;
import com.bixww.threshold.service.BasinStationCountService;
import com.bixww.threshold.service.SsConfigWarnService;
import com.bixww.threshold.vo.BasinThresholdVO;
import com.bixww.duty.config.WarnType;
import com.bixww.duty.query.ConfigWarnQuery;
import com.bixww.xcommon.vo.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/ss/duty/config/basinThreshold")
public class ConfigBasinThresholdController {

    private static final Logger log = LoggerFactory.getLogger(ConfigBasinThresholdController.class);
    @Autowired
    private SsConfigWarnService service;
    @Autowired
    private BasinStationCountService basinStationCountService;

    @GetMapping("/{id}")
    public SsConfigWarn getById(@PathVariable Integer id) {
        return service.getById(id);
    }

    @GetMapping("/list")
    public CommonResult<List<BasinThresholdVO>> list(ConfigWarnQuery configWarnQuery) {
        List<String> warnTypeList = Collections.singletonList(WarnType.Type.BASIN_RAIN.getCode());
        BasinThresholdConverter basinThresholdConverter = new BasinThresholdConverter();
        List<ConfigWarnDTO> list = service.listRelNotify(warnTypeList, configWarnQuery);
        List<BasinThresholdVO> vos = basinThresholdConverter.convertToFrontVO(list);
        basinStationCountService.enrich(vos);
        return CommonResult.success(vos);
    }

    @PostMapping("/save")
    public CommonResult<Integer> save(@RequestBody BasinThresholdVO basinThresholdVO) {
        BasinThresholdConverter basinThresholdConverter = new BasinThresholdConverter();
        List<ConfigWarnDTO> list = basinThresholdConverter.convertToEntities(basinThresholdVO);
        try{
            return CommonResult.success(service.saveAll(list));
        }catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }

    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody BasinThresholdVO basinThresholdVO) {
        BasinThresholdConverter basinThresholdConverter = new BasinThresholdConverter();
        List<ConfigWarnDTO> list = basinThresholdConverter.convertToEntities(basinThresholdVO);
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
            return CommonResult.success(service.delete(stcd, WarnType.Type.ALL_BASIN.getCodes()));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }

    @PostMapping("/updateStatus")
    public CommonResult<Integer> updateStatus(@RequestParam(name = "stcd") String stcd, @RequestParam(name = "status") int status) {
        try {
            return CommonResult.success(service.updateStatus(stcd, WarnType.Type.BASIN_RAIN.getCodes(), status));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }
}

