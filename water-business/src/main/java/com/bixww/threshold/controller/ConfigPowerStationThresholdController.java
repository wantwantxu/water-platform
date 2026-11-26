package com.bixww.threshold.controller;

import com.bixww.threshold.converter.PowerStationThresholdConverter;
import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.threshold.model.SsConfigWarn;
import com.bixww.threshold.service.SsConfigWarnService;
import com.bixww.threshold.vo.PowerStationFlowDownThresholdVO;
import com.bixww.threshold.vo.PowerStationFlowOverThresholdVO;
import com.bixww.threshold.vo.PowerStationFlowUpThresholdVO;
import com.bixww.threshold.vo.PowerStationWaterOverThresholdVO;
import com.bixww.duty.config.WarnType;
import com.bixww.xcommon.vo.CommonResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 电站报警阈值配置：涨幅 / 降幅 / 水位超限 / 流量超限 分路径独立管理。
 */
@RestController
@RequestMapping("/ss/duty/config/powerStationThreshold")
public class ConfigPowerStationThresholdController {

    private static final Logger log = LoggerFactory.getLogger(ConfigPowerStationThresholdController.class);

    @Autowired
    private SsConfigWarnService service;

    @GetMapping("/{id}")
    public SsConfigWarn getById(@PathVariable Integer id) {
        return service.getById(id);
    }

    // ========== 流量涨幅 ==========

    @GetMapping("/flowUp/list")
    public CommonResult<List<PowerStationFlowUpThresholdVO>> listFlowUp() {
        List<String> warnTypes = new ArrayList<>();
        warnTypes.add(WarnType.Type.POWERSTATION_FLOW_UP.getCode());
        warnTypes.add("powerStation_flow_change"); // 历史编码
        List<ConfigWarnDTO> list = service.listRelNotify(warnTypes);
        return CommonResult.success(PowerStationThresholdConverter.toFlowUpFrontList(list));
    }

    @PostMapping("/flowUp/save")
    public CommonResult<Integer> saveFlowUp(@RequestBody PowerStationFlowUpThresholdVO vo) {
        return wrapSave(() -> service.saveAll(Collections.singletonList(PowerStationThresholdConverter.toEntity(vo))));
    }

    @PostMapping("/flowUp/saveBatch")
    public CommonResult<Integer> saveFlowUpBatch(@RequestBody List<PowerStationFlowUpThresholdVO> list) {
        return wrapSave(() -> service.saveAll(mapEntities(list, PowerStationThresholdConverter::toEntity)));
    }

    @PostMapping("/flowUp/update")
    public CommonResult<Integer> updateFlowUp(@RequestBody PowerStationFlowUpThresholdVO vo) {
        return wrapSave(() -> service.updateAll(Collections.singletonList(PowerStationThresholdConverter.toEntity(vo))));
    }

    @GetMapping("/flowUp/delete")
    public CommonResult<Integer> deleteFlowUp(@RequestParam String stcd) {
        return wrapSave(() -> service.delete(stcd, Collections.singletonList(WarnType.Type.POWERSTATION_FLOW_UP.getCode())));
    }

    @PostMapping("/flowUp/updateStatus")
    public CommonResult<Integer> updateFlowUpStatus(@RequestParam String stcd, @RequestParam int status) {
        return wrapSave(() -> service.updateStatus(stcd,
                Collections.singletonList(WarnType.Type.POWERSTATION_FLOW_UP.getCode()), status));
    }

    // ========== 流量降幅 ==========

    @GetMapping("/flowDown/list")
    public CommonResult<List<PowerStationFlowDownThresholdVO>> listFlowDown() {
        List<String> warnTypes = new ArrayList<>();
        warnTypes.add(WarnType.Type.POWERSTATION_FLOW_DOWN.getCode());
        warnTypes.add("powerStation_flow_drop"); // 历史编码
        List<ConfigWarnDTO> list = service.listRelNotify(warnTypes);
        return CommonResult.success(PowerStationThresholdConverter.toFlowDownFrontList(list));
    }

    @PostMapping("/flowDown/save")
    public CommonResult<Integer> saveFlowDown(@RequestBody PowerStationFlowDownThresholdVO vo) {
        return wrapSave(() -> service.saveAll(Collections.singletonList(PowerStationThresholdConverter.toEntity(vo))));
    }

    @PostMapping("/flowDown/saveBatch")
    public CommonResult<Integer> saveFlowDownBatch(@RequestBody List<PowerStationFlowDownThresholdVO> list) {
        return wrapSave(() -> service.saveAll(mapEntities(list, PowerStationThresholdConverter::toEntity)));
    }

    @PostMapping("/flowDown/update")
    public CommonResult<Integer> updateFlowDown(@RequestBody PowerStationFlowDownThresholdVO vo) {
        return wrapSave(() -> service.updateAll(Collections.singletonList(PowerStationThresholdConverter.toEntity(vo))));
    }

    @GetMapping("/flowDown/delete")
    public CommonResult<Integer> deleteFlowDown(@RequestParam String stcd) {
        return wrapSave(() -> service.delete(stcd, Collections.singletonList(WarnType.Type.POWERSTATION_FLOW_DOWN.getCode())));
    }

    @PostMapping("/flowDown/updateStatus")
    public CommonResult<Integer> updateFlowDownStatus(@RequestParam String stcd, @RequestParam int status) {
        return wrapSave(() -> service.updateStatus(stcd,
                Collections.singletonList(WarnType.Type.POWERSTATION_FLOW_DOWN.getCode()), status));
    }

    // ========== 水位超限 ==========

    @GetMapping("/waterOver/list")
    public CommonResult<List<PowerStationWaterOverThresholdVO>> listWaterOver() {
        List<ConfigWarnDTO> list = service.listRelNotify(Collections.singletonList(
                WarnType.Type.POWERSTATION_WATER_OVER.getCode()));
        return CommonResult.success(PowerStationThresholdConverter.toWaterOverFrontList(list));
    }

    @PostMapping("/waterOver/save")
    public CommonResult<Integer> saveWaterOver(@RequestBody PowerStationWaterOverThresholdVO vo) {
        return wrapSave(() -> service.saveAll(Collections.singletonList(PowerStationThresholdConverter.toEntity(vo))));
    }

    @PostMapping("/waterOver/saveBatch")
    public CommonResult<Integer> saveWaterOverBatch(@RequestBody List<PowerStationWaterOverThresholdVO> list) {
        return wrapSave(() -> service.saveAll(mapEntities(list, PowerStationThresholdConverter::toEntity)));
    }

    @PostMapping("/waterOver/update")
    public CommonResult<Integer> updateWaterOver(@RequestBody PowerStationWaterOverThresholdVO vo) {
        return wrapSave(() -> service.updateAll(Collections.singletonList(PowerStationThresholdConverter.toEntity(vo))));
    }

    @GetMapping("/waterOver/delete")
    public CommonResult<Integer> deleteWaterOver(@RequestParam String stcd) {
        return wrapSave(() -> service.delete(stcd, Collections.singletonList(WarnType.Type.POWERSTATION_WATER_OVER.getCode())));
    }

    @PostMapping("/waterOver/updateStatus")
    public CommonResult<Integer> updateWaterOverStatus(@RequestParam String stcd, @RequestParam int status) {
        return wrapSave(() -> service.updateStatus(stcd,
                Collections.singletonList(WarnType.Type.POWERSTATION_WATER_OVER.getCode()), status));
    }

    // ========== 流量超限 ==========

    @GetMapping("/flowOver/list")
    public CommonResult<List<PowerStationFlowOverThresholdVO>> listFlowOver() {
        List<ConfigWarnDTO> list = service.listRelNotify(Collections.singletonList(
                WarnType.Type.POWERSTATION_FLOW_OVER.getCode()));
        return CommonResult.success(PowerStationThresholdConverter.toFlowOverFrontList(list));
    }

    @PostMapping("/flowOver/save")
    public CommonResult<Integer> saveFlowOver(@RequestBody PowerStationFlowOverThresholdVO vo) {
        return wrapSave(() -> service.saveAll(Collections.singletonList(PowerStationThresholdConverter.toEntity(vo))));
    }

    @PostMapping("/flowOver/saveBatch")
    public CommonResult<Integer> saveFlowOverBatch(@RequestBody List<PowerStationFlowOverThresholdVO> list) {
        return wrapSave(() -> service.saveAll(mapEntities(list, PowerStationThresholdConverter::toEntity)));
    }

    @PostMapping("/flowOver/update")
    public CommonResult<Integer> updateFlowOver(@RequestBody PowerStationFlowOverThresholdVO vo) {
        return wrapSave(() -> service.updateAll(Collections.singletonList(PowerStationThresholdConverter.toEntity(vo))));
    }

    @GetMapping("/flowOver/delete")
    public CommonResult<Integer> deleteFlowOver(@RequestParam String stcd) {
        return wrapSave(() -> service.delete(stcd, Collections.singletonList(WarnType.Type.POWERSTATION_FLOW_OVER.getCode())));
    }

    @PostMapping("/flowOver/updateStatus")
    public CommonResult<Integer> updateFlowOverStatus(@RequestParam String stcd, @RequestParam int status) {
        return wrapSave(() -> service.updateStatus(stcd,
                Collections.singletonList(WarnType.Type.POWERSTATION_FLOW_OVER.getCode()), status));
    }

    private <T> List<ConfigWarnDTO> mapEntities(List<T> list, Function<T, ConfigWarnDTO> mapper) {
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        return list.stream().map(mapper).collect(Collectors.toList());
    }

    private CommonResult<Integer> wrapSave(SaveAction action) {
        try {
            return CommonResult.success(action.run());
        } catch (Exception e) {
            log.error("电站报警配置接口处理异常", e);
            return CommonResult.failed();
        }
    }

    @FunctionalInterface
    private interface SaveAction {
        int run() throws Exception;
    }
}
