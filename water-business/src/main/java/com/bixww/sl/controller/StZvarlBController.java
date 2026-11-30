package com.bixww.sl.controller;

import com.bixww.sl.model.StZvarlB;
import com.bixww.sl.service.StZvarlBService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * (StZvarlB)表控制层
 *
 * @author makejava
 * @since 2022-12-28 14:26:24
 */
@RestController
@RequestMapping("/sl/stZvarlB")
public class StZvarlBController  {
    /**
     * 服务对象
     */
    @Resource
    private StZvarlBService stZvarlBService;

    /**
     * 查询所有数据
     * @param stcd 查询实体
     * @return 所有数据
     */
    @ApiOperation("查询")
    @RequestMapping(value = "/list")
    public CommonResult list(String stcd) {
        List<StZvarlB> list = stZvarlBService.list(stcd);
        return CommonResult.success(list);
    }

    @ApiOperation("查询库容")
    @RequestMapping(value = "/getW")
    public CommonResult getW(String stcd, BigDecimal rz) {
        BigDecimal w = stZvarlBService.getW(stcd, rz);
        return CommonResult.success(w);
    }

    /**
     * 新增/修改单条点据。编辑时通过 oldMstm/oldPtno 传入原键。
     */
    @ApiOperation(value = "新增/修改单条点据")
    @PostMapping("/save")
    public CommonResult save(@RequestBody StZvarlB point,
                             @RequestParam(value = "oldMstm", required = false) String oldMstm,
                             @RequestParam(value = "oldPtno", required = false) BigDecimal oldPtno) {
        java.util.Date oldMstmDate = parseDate(oldMstm);
        try {
            stZvarlBService.save(point, oldMstmDate, oldPtno);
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
    public CommonResult delete(@RequestBody StZvarlB key) {
        try {
            stZvarlBService.delete(key.getStcd(), key.getMstm(), key.getPtno());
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
    public CommonResult<Integer> deleteMultiple(@RequestBody List<StZvarlB> keys) {
        int count = 0;
        for (StZvarlB key : keys) {
            stZvarlBService.delete(key.getStcd(), key.getMstm(), key.getPtno());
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
        return CommonResult.success(stZvarlBService.stations());
    }

    /**
     * 删除整条曲线（body 传 stcd/mstm，日期由 Jackson 解析），返回删除点数
     */
    @ApiOperation(value = "删除整条曲线")
    @PostMapping("/deleteCurve")
    public CommonResult deleteCurve(@RequestBody StZvarlB key) {
        try {
            int rows = stZvarlBService.deleteCurve(key.getStcd(), key.getMstm());
            return CommonResult.success(rows);
        } catch (IllegalArgumentException e) {
            return CommonResult.failed(e.getMessage());
        } catch (Exception e) {
            return CommonResult.failed(e.getMessage() != null ? e.getMessage() : "删除失败");
        }
    }

    /**
     * 导入
     */
    @ApiOperation(value = "Excel导入")
    @PostMapping("/import")
    @ResponseBody
    public CommonResult<Map<String, Object>> importExcel(@RequestParam("file") MultipartFile file,
                                                         @RequestParam(value = "stcd", required = false) String stcd) {
        return CommonResult.success(stZvarlBService.importData(file, stcd));
    }

    @GetMapping("/export")
    @ApiOperation(value = "Excel导出")
    public void exportExcel(HttpServletResponse response, String stcd) {
        stZvarlBService.exportData(response, stcd);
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
