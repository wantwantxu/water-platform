package com.bixww.threshold.controller;

import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.threshold.service.SsConfigWarnService;
import com.bixww.threshold.vo.ColorThresholdVO;
import com.bixww.threshold.converter.ColorThresholdConverter;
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
@RequestMapping("/ss/duty/config/colorThreshold")
public class ConfigColorThresholdController {

    private static final Logger log = LoggerFactory.getLogger(ConfigColorThresholdController.class);
    @Autowired
    private SsConfigWarnService service;
    @GetMapping("/list")
    public CommonResult<List<ColorThresholdVO>> list(ConfigWarnQuery configWarnQuery) {
        List warnTypeList = WarnType.getBusinessCodes(WarnType.Type.ALL_COLORS);
        ColorThresholdConverter colorThresholdConverter = new ColorThresholdConverter();
        List<ConfigWarnDTO> list = service.listRelNotify(warnTypeList, configWarnQuery);
        return CommonResult.success(colorThresholdConverter.convertToFrontVO(list));
    }

    @PostMapping("/save")
    public CommonResult<Integer> save(@RequestBody ColorThresholdVO colorThresholdVO) {
        ColorThresholdConverter colorThresholdConverter = new ColorThresholdConverter();
        List<ConfigWarnDTO> list = colorThresholdConverter.convertToEntities(colorThresholdVO);
        try{
            return CommonResult.success(service.saveAll(list));
        }catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }

    @PostMapping("/saveBatch")
    public CommonResult<Integer> saveAll(@RequestBody List<ColorThresholdVO> colorThresholdVOList) {
        try {
            List<ConfigWarnDTO> saveAll = new ArrayList<>();
            for(ColorThresholdVO colorThresholdVO : colorThresholdVOList) {
                ColorThresholdConverter colorThresholdConverter = new ColorThresholdConverter();
                List<ConfigWarnDTO> dtoList = colorThresholdConverter.convertToEntities(colorThresholdVO);
                saveAll.addAll(dtoList);
            }
            return CommonResult.success(service.saveAll(saveAll));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }
    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody ColorThresholdVO colorThresholdVO) {
        ColorThresholdConverter colorThresholdConverter = new ColorThresholdConverter();
        List<ConfigWarnDTO> list = colorThresholdConverter.convertToEntities(colorThresholdVO);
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
            return CommonResult.success(service.delete(stcd, WarnType.Type.ALL_COLORS.getCodes()));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }

    @PostMapping("/updateStatus")
    public CommonResult<Integer> updateStatus(@RequestParam(name = "stcd") String stcd, @RequestParam(name = "status") int status) {
        try {
            return CommonResult.success(service.updateStatus(stcd, WarnType.Type.ALL_COLORS.getCodes(), status));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }
}

