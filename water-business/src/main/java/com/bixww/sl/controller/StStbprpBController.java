package com.bixww.sl.controller;

import com.bixww.auth.abac.cache.PolicyCacheManager;
import com.bixww.sl.model.StStbprpB;
import com.bixww.sl.query.StationQuery;
import com.bixww.sl.service.StStbprpBService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import com.bixww.common.vo.CommonResult;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

/**
 * @description 测站基本属性表Controller
 * @author water-platform
 * @date 2021-03-25 21:56:25
 */
@RestController
@RequestMapping("/sl/stStbprpB")
public class StStbprpBController {

    private final StStbprpBService service;

    @Autowired(required = false)
    private PolicyCacheManager policyCacheManager;

    public StStbprpBController(StStbprpBService service) {
        this.service = service;
    }
    @GetMapping("/get")
    public CommonResult<StStbprpB> get(@RequestParam String stcd) {
        return CommonResult.success(service.get(stcd));
    }

    /**
     * 查询测站列表
     * 支持按 stcd, stnm, 行政区, 流域, 河流, 站类 查询
     * @param query 查询条件
     * @return 测站列表
     */
    @GetMapping("/list")
    public CommonResult<List<StStbprpB>> list(StationQuery query) {
        return CommonResult.success(service.list(query));
    }

    /**
     * 按测站编码或测站名称模糊搜索
     * @param keyword 关键字，可匹配 stcd 或 stnm
     * @return 测站列表
     */
    @GetMapping("/search")
    public CommonResult<List<StStbprpB>> search(@RequestParam String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return CommonResult.success(Collections.emptyList());
        }
        return CommonResult.success(service.listByKeyword(keyword.trim()));
    }

    @PostMapping
    public CommonResult<Integer> save(@RequestBody StStbprpB station) {
        int count = service.insert(station);
        notifyStationChangeIfNeeded(count);
        return CommonResult.success(count);
    }

    @PostMapping("/saveBatch")
    public CommonResult<Integer> save(@RequestBody List<StStbprpB> stations) {
        int count = service.insertBatch(stations);
        notifyStationChangeIfNeeded(count);
        return CommonResult.success(count);
    }

    @DeleteMapping("/{stcd}")
    public CommonResult<Integer> delete(@PathVariable String stcd) {
        int count = service.deleteByStcd(stcd);
        notifyStationChangeIfNeeded(count);
        return CommonResult.success(count);
    }

    @DeleteMapping("/deleteMultiple")
    public CommonResult<Integer> deleteMultiple(@RequestBody List<String> stcds) {
        if (stcds == null || stcds.isEmpty()) {
            return CommonResult.success(0);
        }
        int count = 0;
        for (String stcd : stcds) {
            count += service.deleteByStcd(stcd);
        }
        notifyStationChangeIfNeeded(count);
        return CommonResult.success(count);
    }

    @PutMapping
    public CommonResult<Integer> update(@RequestBody StStbprpB station) {
        int count = service.update(station);
        notifyStationChangeIfNeeded(count);
        return CommonResult.success(count);
    }
    @GetMapping("/listAll")
    public CommonResult<List<StStbprpB>> listAll() {
        return CommonResult.success(service.listAll());
    }

    private void notifyStationChangeIfNeeded(int count) {
        if (count <= 0 || policyCacheManager == null) {
            return;
        }
        try {
            policyCacheManager.notifyStationChange();
        } catch (Exception e) {
            // 缓存通知失败不能影响测站主流程，授权最多在 TTL 后自然失效。
            org.slf4j.LoggerFactory.getLogger(StStbprpBController.class)
                    .warn("通知站点属性变更失败", e);
        }
    }

}
