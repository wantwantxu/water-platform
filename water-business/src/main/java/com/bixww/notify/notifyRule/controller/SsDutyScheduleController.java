package com.bixww.notify.notifyRule.controller;

import com.alibaba.excel.EasyExcel;
import com.bixww.notify.notifyRule.dto.DutyImportDTO;
import com.bixww.notify.notifyRule.dto.ImportResultDTO;
import com.bixww.notify.notifyRule.listener.DutyImportListener;
import com.bixww.notify.notifyRule.model.SsDutySchedule;
import com.bixww.notify.notifyRule.query.DutyScheduleQuery;
import com.bixww.notify.notifyRule.service.SsDutyScheduleService;
import com.bixww.xcommon.vo.CommonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping(value = "/ss/notify/dutySchedule")
public class SsDutyScheduleController {

    @Autowired
    private SsDutyScheduleService service;

    /**
     * 得到当前值班人员
     * @return
     */
    @RequestMapping(value = "/listDutyPersonnel")
    @ResponseBody
    public CommonResult<List<SsDutySchedule>> listDutyPersonnel() {
        List<SsDutySchedule> list = service.listDutyPersonnel();
        return CommonResult.success(list);
    }

    @GetMapping(value = "/exportDutySchedule")
    public void exportDutySchedule(DutyScheduleQuery query, HttpServletResponse response) throws IOException {
        // 1. 从数据库获取原始数据
        List<SsDutySchedule> records = service.list(query);

        // 2. 行转列转换
        List<Map<String, Object>> exportData = service.dynamicConvertToPivotTable(records);

        // 3. 动态生成表头（获取所有角色类型）
        Set<String> roles = records.stream()
                .map(SsDutySchedule::getDutyRole)
                .collect(Collectors.toSet());

        List<List<String>> head = new ArrayList<>();
        head.add(Collections.singletonList("日期"));
        roles.forEach(role -> head.add(Collections.singletonList(role)));

        // 4. 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=duty_schedule.xlsx");

        // 5. 导出Excel
        EasyExcel.write(response.getOutputStream())
                .head(head)
                .sheet("值班表")
                .doWrite(exportData);
    }


    @PostMapping(value = "/importDutySchedule")
    @ResponseBody
    public CommonResult<ImportResultDTO> importFromExcel(@RequestParam("file") MultipartFile file,
                                        @RequestParam(value = "scheduleDate", required = false) Date scheduleDate) throws IOException {
        if (file == null || file.isEmpty()) {
            return CommonResult.failed("上传文件不能为空");
        }
        long start = System.currentTimeMillis();
        // 1. 创建监听器
        DutyImportListener listener = new DutyImportListener(service, scheduleDate);

        // 2. 读取Excel
        EasyExcel.read(file.getInputStream(), DutyImportDTO.class, listener)
                .sheet()
                .headRowNumber(1) // 跳过表头
                .doRead();

        // 3. 返回导入数量
        ImportResultDTO result = listener.getImportResult();
        result.setCostTime(System.currentTimeMillis() - start);
        return CommonResult.success(result);
    }



    /**
     * 值班中心值班人员接口
     * @return
     */
    @RequestMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<SsDutySchedule>> list(DutyScheduleQuery query) {
        List<SsDutySchedule> list = service.list(query);
        return CommonResult.success(list);
    }

    /**
     * 保存
     * @return
     */
    @RequestMapping(value = "/save")
    @ResponseBody
    public CommonResult<Integer> save(@RequestBody SsDutySchedule ssDutySchedule) {
        try {
            int result = service.save(ssDutySchedule);
            return CommonResult.success(result);
        } catch (IllegalArgumentException e) {
            // 业务校验失败：把真实原因（如"同一天同角色已存在排班"）带给前端，便于定位
            return CommonResult.failed(e.getMessage());
        } catch (Exception e) {
            log.error("保存值班排班失败: {}", ssDutySchedule, e);
            // 兜底：带出根因消息（如 DB 字段超长），避免被全局处理器压成笼统"系统异常"
            String rootMsg = e.getCause() != null && e.getCause().getMessage() != null
                    ? e.getCause().getMessage() : e.getMessage();
            return CommonResult.failed("保存失败：" + rootMsg);
        }
    }

    /**
     * 删除
     * @return
     */
    @RequestMapping(value = "/delete")
    @ResponseBody
    public CommonResult<Integer> delete(@RequestParam(name = "id") Integer id) {
        int result = service.delete(id);
        return CommonResult.success(result);
    }

    /**
     * 修改
     * @return
     */
    @RequestMapping(value = "/update")
    @ResponseBody
    public CommonResult<Integer> update(@RequestBody SsDutySchedule ssDutySchedule) {
        try {
            int result = service.update(ssDutySchedule);
            return CommonResult.success(result);
        } catch (IllegalArgumentException e) {
            return CommonResult.failed(e.getMessage());
        } catch (Exception e) {
            log.error("更新值班排班失败: {}", ssDutySchedule, e);
            String rootMsg = e.getCause() != null && e.getCause().getMessage() != null
                    ? e.getCause().getMessage() : e.getMessage();
            return CommonResult.failed("更新失败：" + rootMsg);
        }
    }

    /**
     * 调班（标记为手工调整）
     */
    @PostMapping(value = "/adjust")
    @ResponseBody
    public CommonResult<Integer> adjust(@RequestBody SsDutySchedule ssDutySchedule) {
        try {
            ssDutySchedule.setIsManuallyAdjusted(1);
            int result = service.update(ssDutySchedule);
            return CommonResult.success(result);
        } catch (IllegalArgumentException e) {
            return CommonResult.failed(e.getMessage());
        } catch (Exception e) {
            log.error("调班失败: {}", ssDutySchedule, e);
            String rootMsg = e.getCause() != null && e.getCause().getMessage() != null
                    ? e.getCause().getMessage() : e.getMessage();
            return CommonResult.failed("调班失败：" + rootMsg);
        }
    }
}
