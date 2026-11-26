package com.bixww.threshold.controller;

import com.bixww.threshold.converter.GateStationConditionThresholdConverter;
import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.threshold.model.SsConfigWarn;
import com.bixww.threshold.service.SsConfigWarnService;
import com.bixww.threshold.vo.GateStationConditionThresholdVO;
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
 * 闸站工况阈值配置（电压/电流/开度，支持 ＞ / ＜ / 区间外）
 */
@RestController
@RequestMapping("/ss/duty/config/gateStationConditionThreshold")
public class ConfigGateStationConditionThresholdController {

    private static final Logger log = LoggerFactory.getLogger(ConfigGateStationConditionThresholdController.class);
    @Autowired
    private SsConfigWarnService service;

    private List<String> allWarnTypes() {
        List<String> warnTypeList = new ArrayList<>();
        warnTypeList.add(WarnTypeEnum.Type.VOLTAGE_OVER_THRESHOLD.getCode());
        warnTypeList.add(WarnTypeEnum.Type.CURRENT_OVER_THRESHOLD.getCode());
        warnTypeList.add(WarnTypeEnum.Type.GATE_OPEN_OVER_THRESHOLD.getCode());
        return warnTypeList;
    }

    @GetMapping("/{id}")
    public SsConfigWarn getById(@PathVariable Integer id) {
        return service.getById(id);
    }

    @GetMapping("/list")
    public CommonResult<List<GateStationConditionThresholdVO>> list(ConfigWarnQuery configWarnQuery) {
        GateStationConditionThresholdConverter converter = new GateStationConditionThresholdConverter();
        List<ConfigWarnDTO> list = service.listRelNotify(allWarnTypes(), configWarnQuery);
        return CommonResult.success(converter.convertToFrontVO(list));
    }

    @PostMapping("/save")
    public CommonResult<Integer> save(@RequestBody GateStationConditionThresholdVO vo) {
        GateStationConditionThresholdConverter converter = new GateStationConditionThresholdConverter();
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

    @PostMapping("/saveBatch")
    public CommonResult<Integer> saveAll(@RequestBody List<GateStationConditionThresholdVO> voList) {
        try {
            int count = 0;
            List<ConfigWarnDTO> saveAll = new ArrayList<>();
            for (GateStationConditionThresholdVO vo : voList) {
                GateStationConditionThresholdConverter converter = new GateStationConditionThresholdConverter();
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
    public CommonResult<Integer> update(@RequestBody GateStationConditionThresholdVO vo) {
        GateStationConditionThresholdConverter converter = new GateStationConditionThresholdConverter();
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
