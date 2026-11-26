package com.bixww.forecast.pa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.bixww.forecast.pa.mapper.SsPaStationParamsMapper;
import com.bixww.forecast.pa.mapper.SsPaPlanParamsMapper;
import com.bixww.forecast.pa.model.SsPaPlanParams;
import com.bixww.forecast.pa.model.SsPaStationParams;
import com.bixww.forecast.pa.service.SsPaStationParamsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class SsPaStationParamsServiceImpl implements SsPaStationParamsService {
    @Autowired
    private SsPaStationParamsMapper mapper;
    @Autowired
    private SsPaPlanParamsMapper ssPaStcdManagemapper;


    @Override
    public BigDecimal getMaxValueByStcd(String stcd) {
        if (stcd == null || stcd.trim().isEmpty()) {
            return null;
        }

        SsPaStationParams record = mapper.selectOne(
                new LambdaQueryWrapper<SsPaStationParams>()
                        .eq(SsPaStationParams::getStcd, stcd)
                        .last("LIMIT 1") // 保证只取一条
        );

        return record != null ? record.getMaxValue() : null;
    }

    @Override
    public Integer update(SsPaStationParams SsPaStationParams) {
        List<SsPaStationParams>  list=mapper.list(SsPaStationParams);
        Integer  row=mapper.updateById(SsPaStationParams);
        if(row>0){
            UpdateWrapper<SsPaPlanParams> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("STCD",list.get(0).getStcd());

            //流域表中的测站的最大值修改后，同步将测站表中的最大值也修改
             SsPaPlanParams data=new SsPaPlanParams();
             data.setMaxValue(SsPaStationParams.getMaxValue());
             ssPaStcdManagemapper.update(data, updateWrapper);
        }
        return 1;
    }
}
