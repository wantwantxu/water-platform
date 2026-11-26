package com.bixww.forecast.pa.service.impl;

import com.bixww.forecast.pa.dto.SsPaValueDTO;
import com.bixww.forecast.pa.mapper.SsPaPartitionResultMapper;
import com.bixww.forecast.pa.model.*;
import com.bixww.forecast.pa.service.*;
import com.bixww.xcommon.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Service
public class SsPaPartitionResultServiceImpl implements SsPaPartitionResultService {

    @Autowired
    private SsPaValueService ssPaValueService;
    @Autowired
    private SsPaPartitionResultMapper ssPaPartitionResultMapper;


    /**
     * 分区 PA = Σ(站点PA × stationWeight) × partitionWeight
     */
    @Override
    public BigDecimal calculatePartitionPa(Integer planId,
                                           Integer partitionId,
                                           LocalDate calcDate,
                                           BigDecimal partitionWeight) {
        // ① 获取分区下所有测站
        List<SsPaValueDTO> stList =
                ssPaValueService.listByPartitionId(partitionId);

        if (stList == null || stList.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal sum = BigDecimal.ZERO;
        for (SsPaValueDTO st : stList) {
            // 读取测站当天 PA
            SsPaValueDTO paValue = ssPaValueService.getPaValue(planId, st.getStcd(), calcDate);
            if (paValue == null) continue;
            // 加权
            sum = sum.add(paValue.getPaValue());
        }
        // 乘上分区权重
        return sum.multiply(partitionWeight);
    }


    /**
     * 保存分区 PA 结果
     */
    @Override
    public void savePartitionResult(Integer planId,
                                    Integer partitionId,
                                    LocalDate calcDate,
                                    BigDecimal value) {

        SsPaPartitionResult result = new SsPaPartitionResult();
        result.setPlanId(planId);
        result.setPartitionId(partitionId);
        result.setCalcDate(DateUtils.toDate(calcDate));
        result.setPartitionPa(value);

        ssPaPartitionResultMapper.insert(result);
    }
}
