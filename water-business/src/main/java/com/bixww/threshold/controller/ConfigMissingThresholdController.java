package com.bixww.threshold.controller;

import com.bixww.threshold.converter.MissingThresholdConverter;
import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.threshold.model.SsConfigWarn;
import com.bixww.threshold.service.SsConfigWarnService;
import com.bixww.threshold.vo.MissingThresholdVO;
import com.bixww.duty.config.WarnType;
import com.bixww.duty.query.ConfigWarnQuery;
import com.bixww.xcommon.util.StringUtils;
import com.bixww.xcommon.vo.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/ss/duty/config/missing")
public class ConfigMissingThresholdController {

    private static final Logger log = LoggerFactory.getLogger(ConfigMissingThresholdController.class);
    @Autowired
    private SsConfigWarnService service;

    @GetMapping("/{id}")
    public SsConfigWarn getById(@PathVariable Integer id) {
        return service.getById(id);
    }

    @GetMapping("/list")
    public CommonResult<List<MissingThresholdVO>> list(ConfigWarnQuery configWarnQuery) {
        List<String> warnTypeList = resolveWarnTypes(configWarnQuery == null ? null : configWarnQuery.getWarnType());
        MissingThresholdConverter converter = new MissingThresholdConverter();
        List<ConfigWarnDTO> list = service.listRelNotify(warnTypeList, configWarnQuery);
        return CommonResult.success(converter.convertToFrontVO(list));
    }

    @PostMapping("/saveBatch")
    public CommonResult<Integer> saveAll(@RequestBody List<MissingThresholdVO> missingThresholdVOList) {
        try {
            int count = 0;
            for (MissingThresholdVO vo : missingThresholdVOList) {
                count += replaceByWarnType(vo);
            }
            return CommonResult.success(count);
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }

    @PostMapping("/save")
    public CommonResult<Integer> save(@RequestBody MissingThresholdVO missingThresholdVO) {
        try {
            return CommonResult.success(replaceByWarnType(missingThresholdVO));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }

    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody MissingThresholdVO missingThresholdVO) {
        try {
            return CommonResult.success(replaceByWarnType(missingThresholdVO));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }

    @GetMapping("/delete")
    public CommonResult<Integer> delete(@RequestParam(name = "stcd") String stcd,
                               @RequestParam(name = "warnType", required = false) String warnType) {
        try {
            return CommonResult.success(service.delete(stcd, resolveWarnTypes(warnType)));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }

    @PostMapping("/updateStatus")
    public CommonResult<Integer> updateStatus(@RequestParam(name = "stcd") String stcd,
                                     @RequestParam(name = "status") int status,
                                     @RequestParam(name = "warnType", required = false) String warnType) {
        try {
            return CommonResult.success(service.updateStatus(stcd, resolveWarnTypes(warnType), status));
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return CommonResult.failed();
        }
    }

    /**
     * 段制变更会改 duration，先删再插，避免留下旧段制脏数据。
     */
    private int replaceByWarnType(MissingThresholdVO vo) {
        MissingThresholdConverter converter = new MissingThresholdConverter();
        List<ConfigWarnDTO> list = converter.convertToEntities(vo);
        if (list.isEmpty()) {
            throw new IllegalArgumentException("缺报配置参数不完整");
        }
        String warnType = list.get(0).getWarnType();
        int count = service.delete(vo.getStcd(), Collections.singletonList(warnType));
        count += service.saveAll(list);
        return count;
    }

    private List<String> resolveWarnTypes(String warnType) {
        if (StringUtils.isNotBlank(warnType)) {
            return Collections.singletonList(warnType);
        }
        return WarnType.getBusinessCodes(WarnType.Type.ALL_MISSING);
    }
}
