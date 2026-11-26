package com.bixww.notify.notifyRule.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.bixww.notify.notifyRule.dto.DutyImportDTO;
import com.bixww.notify.notifyRule.dto.ImportResultDTO;
import com.bixww.notify.notifyRule.dto.ImportRowErrorDTO;
import com.bixww.notify.notifyRule.service.SsDutyScheduleService;
import com.bixww.xcommon.util.JsonUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class DutyImportListener extends AnalysisEventListener<DutyImportDTO> {

    private static final int BATCH_SIZE = 100;
    private final SsDutyScheduleService ssDutyScheduleService;
    private final Date scheduleDate;
    private final ImportResultDTO importResult = new ImportResultDTO();
    private final List<DutyImportDTO> batchList = new ArrayList<>();

    public DutyImportListener(SsDutyScheduleService service, Date scheduleDate) {
        this.ssDutyScheduleService = service;
        this.scheduleDate = scheduleDate;
    }

    @Override
    public void invoke(DutyImportDTO data, AnalysisContext context) {
        batchList.add(data);
        if (batchList.size() >= BATCH_SIZE) {
            processBatch(context);
            batchList.clear();
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (!batchList.isEmpty()) {
            processBatch(context);
        }
    }

    private void processBatch(AnalysisContext context) {
        for (DutyImportDTO dto : batchList) {
            try {
                ssDutyScheduleService.saveImportData(dto, scheduleDate);
                importResult.setSuccessCount(importResult.getSuccessCount() + 1);
            } catch (Exception e) {
                int rowNum = context.readRowHolder().getRowIndex() + 1; // 转为1-based
                String rowData = JsonUtils.objToJson(dto);
                importResult.getErrors().add(new ImportRowErrorDTO(
                        rowNum,
                        rowData,
                        e.getMessage()
                ));
                importResult.setErrorCount(importResult.getErrorCount() + 1);
            }
        }
    }

    public ImportResultDTO getImportResult() {
        return importResult;
    }
}