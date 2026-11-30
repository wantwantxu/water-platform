package com.bixww.sl.controller;

import com.bixww.sl.model.StZqrlB;
import com.bixww.sl.service.StZqrlBService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * (StZqrlB)表控制层
 *
 * @author makejava
 * @since 2022-12-28 11:31:09
 */
@RestController
@RequestMapping("/sl/stZqrlB")
public class StZqrlBController {
    /**
     * 服务对象
     */
    @Autowired
    private StZqrlBService stZqrlBService;
    /**
     * 查询所有数据
     * @param stcd 查询实体
     * @return 所有数据
     */
    @ApiOperation("查询")
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    public CommonResult<List<StZqrlB>> list(String stcd) {
        List<StZqrlB> list = stZqrlBService.list(stcd);
        return CommonResult.success(list);
    }

    /**
     * 导入
     */
    @ApiOperation(value = "Excel导入")
    @RequestMapping(value = "/import",method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Map<String, Object>> importExcel(@RequestParam("file") MultipartFile file,
                                                         @RequestParam(value = "stcd", required = false) String stcd){
        return CommonResult.success(stZqrlBService.importData(file, stcd));
    }

    @GetMapping("/export")
    @ApiOperation(value = "Excel导出")
    public void exportExcel(HttpServletResponse response, String stcd){
        stZqrlBService.exportData(response,stcd);
    }

    /**
     * 新增/修改单条点据。编辑时通过 oldLnnm/oldBgtm/oldPtno 传入原键。
     */
    @ApiOperation(value = "新增/修改单条点据")
    @PostMapping("/save")
    public CommonResult save(@RequestBody StZqrlB point,
                             @RequestParam(value = "oldLnnm", required = false) String oldLnnm,
                             @RequestParam(value = "oldBgtm", required = false) String oldBgtm,
                             @RequestParam(value = "oldPtno", required = false) java.math.BigDecimal oldPtno) {
        java.util.Date oldBgtmDate = parseDate(oldBgtm);
        try {
            stZqrlBService.save(point, oldLnnm, oldBgtmDate, oldPtno);
            return CommonResult.success();
        } catch (IllegalArgumentException e) {
            return CommonResult.failed(e.getMessage());
        } catch (Exception e) {
            return CommonResult.failed(e.getMessage() != null ? e.getMessage() : "保存失败");
        }
    }

    /**
     * 按复合键删除单条点据（键字段通过请求体传入，日期由 Jackson 解析以保证与列表一致）
     */
    @ApiOperation(value = "删除单条点据")
    @PostMapping("/delete")
    public CommonResult delete(@RequestBody StZqrlB key) {
        try {
            stZqrlBService.delete(key.getStcd(), key.getLnnm(), key.getBgtm(), key.getPtno());
            return CommonResult.success();
        } catch (IllegalArgumentException e) {
            return CommonResult.failed(e.getMessage());
        } catch (Exception e) {
            return CommonResult.failed(e.getMessage() != null ? e.getMessage() : "删除失败");
        }
    }

    @ApiOperation(value = "批量删除点据")
    @PostMapping("/deleteMultiple")
    @Transactional
    public CommonResult<Integer> deleteMultiple(@RequestBody List<StZqrlB> keys) {
        int count = 0;
        for (StZqrlB key : keys) {
            stZqrlBService.delete(key.getStcd(), key.getLnnm(), key.getBgtm(), key.getPtno());
            count++;
        }
        return CommonResult.success(count);
    }

    /**
     * 以曲线表为主的站点列表（只列已有曲线数据的站点，关联测站表补名称，含曲线数/点数）
     */
    @ApiOperation(value = "曲线站点列表")
    @GetMapping("/stations")
    public CommonResult stations() {
        return CommonResult.success(stZqrlBService.stations());
    }

    /**
     * 删除整条曲线（body 传 stcd/lnnm/bgtm，日期由 Jackson 解析），返回删除点数
     */
    @ApiOperation(value = "删除整条曲线")
    @PostMapping("/deleteCurve")
    public CommonResult deleteCurve(@RequestBody StZqrlB key) {
        try {
            int rows = stZqrlBService.deleteCurve(key.getStcd(), key.getLnnm(), key.getBgtm());
            return CommonResult.success(rows);
        } catch (IllegalArgumentException e) {
            return CommonResult.failed(e.getMessage());
        } catch (Exception e) {
            return CommonResult.failed(e.getMessage() != null ? e.getMessage() : "删除失败");
        }
    }


    /** 兼容 "yyyy-MM-dd HH:mm:ss" / ISO 的参数日期解析 */
    static java.util.Date parseDate(String v) {
        if (v == null || v.trim().isEmpty()) {
            return null;
        }
        for (String p : new String[]{"yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd'T'HH:mm:ss", "yyyy-MM-dd"}) {
            try {
                return new java.text.SimpleDateFormat(p).parse(v.trim());
            } catch (Exception ignored) {
            }
        }
        return null;
    }
}
