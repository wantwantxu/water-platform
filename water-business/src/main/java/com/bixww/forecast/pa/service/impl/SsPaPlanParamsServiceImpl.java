package com.bixww.forecast.pa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.forecast.pa.mapper.SsPaPlanParamsMapper;
import com.bixww.forecast.pa.model.SsPaPlanParams;
import com.bixww.forecast.pa.query.PaKQuery;
import com.bixww.forecast.pa.query.SsPaPlanParamsQuery;
import com.bixww.forecast.pa.service.SsPaPlanParamsService;
import com.bixww.xcommon.util.DateUtils;
import com.bixww.xcommon.vo.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
public class SsPaPlanParamsServiceImpl implements SsPaPlanParamsService {

    @Autowired
    private SsPaPlanParamsMapper mapper;

    @Override
    public List<SsPaPlanParams> list(SsPaPlanParamsQuery query) {
        return mapper.list(query);
    }

    @Override
    public Page<SsPaPlanParams> list(Page<SsPaPlanParams> page, SsPaPlanParamsQuery query) {
        return mapper.list(page, query);
    }


    /**
     * 判断是否存在重复记录（同一方案 + 测站）
     * @param planId 方案ID
     * @param stcd 测站编码
     * @return true 表示存在重复；false 表示不重复
     */
    @Override
    public boolean existByPlanIdAndStcd(Integer planId, String stcd) {
        if (planId == null || stcd == null) {
            return false;
        }

        LambdaQueryWrapper<SsPaPlanParams> query = new LambdaQueryWrapper<>();
        query.eq(SsPaPlanParams::getPlanId, planId)
                .eq(SsPaPlanParams::getStcd, stcd)
                .last("LIMIT 1");

        return mapper.selectCount(query) > 0;
    }

    @Override
    public List<SsPaPlanParams> list(Integer planId) {
        if (planId == null) {
            return null;
        }

        LambdaQueryWrapper<SsPaPlanParams> query = new LambdaQueryWrapper<>();
        query.eq(SsPaPlanParams::getPlanId, planId);
        return mapper.selectList(query);
    }


    /**
     * 更新单条记录
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(SsPaPlanParams ssPaPlanParams) {
        int row = mapper.updateById(ssPaPlanParams);
        return row;
    }

    /**
     * 插入单条记录（带唯一性检查）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insert(SsPaPlanParams ssPaPlanParams) {
        Integer planId = ssPaPlanParams.getPlanId();
        String stcd = ssPaPlanParams.getStcd();

        boolean exist = existByPlanIdAndStcd(planId, stcd);
        if (exist) {
            log.warn("Duplicate insert ignored: projectId={}, stcd={}", ssPaPlanParams.getPlanId(), ssPaPlanParams.getStcd());
            return 0;
        }
        return mapper.insert(ssPaPlanParams);
    }

    /**
     * 批量插入（过滤重复测站）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insert(List<SsPaPlanParams> list) {
        int result = 0;
        for (SsPaPlanParams params : list) {
            result += insert(params);
        }
        return result;
    }



    /**
     * 删除方案参数及对应Pa值
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int delete(SsPaPlanParams ssPaPlanParams) {
        int row = mapper.deleteById(ssPaPlanParams.getId());

        LambdaQueryWrapper<SsPaPlanParams> query = new LambdaQueryWrapper<>();
        query.eq(SsPaPlanParams::getPlanId, ssPaPlanParams.getPlanId());
        query.eq(SsPaPlanParams::getStcd, ssPaPlanParams.getStcd());
        row += mapper.delete(query);
        return row;
    }

    @Override
    public int deleteByPartitionId(Integer partitionId) {
        LambdaQueryWrapper<SsPaPlanParams> query = new LambdaQueryWrapper<>();
        query.eq(SsPaPlanParams::getPartitionId, partitionId);
        int row = mapper.delete(query);
        return row;
    }

    @Override
    public int deleteByPlanId(Integer planId) {
        LambdaQueryWrapper<SsPaPlanParams> query = new LambdaQueryWrapper<>();
        query.eq(SsPaPlanParams::getPlanId, planId);
        int row = mapper.delete(query);
        return row;
    }

    /**
     * 批量更新
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateList(List<SsPaPlanParams> list) {
        for (SsPaPlanParams param : list) {
            mapper.updateById(param);
        }
        return 1;
    }

    @Override
    public BigDecimal getKValue(Integer planId, String stcd) {
        PaKQuery query = new PaKQuery();
        query.setPlanId(planId);
        query.setStcd(stcd);
        query.setDate(DateUtils.currentDate());
        return getKValueForMonth(query);
    }

    /**
     * 获取指定日期的K值（自动根据月份选择字段）
     */
    @Override
    public BigDecimal getKValueForMonth(PaKQuery query) {
        if (query == null || query.getPlanId() == null || query.getStcd() == null || query.getDate() == null) {
            return BigDecimal.ZERO;
        }

        SsPaPlanParams params = mapper.selectOne(
                new LambdaQueryWrapper<SsPaPlanParams>()
                        .eq(SsPaPlanParams::getPlanId, query.getPlanId())
                        .eq(SsPaPlanParams::getStcd, query.getStcd())
                        .last("LIMIT 1")
        );

        if (params == null) return BigDecimal.ZERO;

        int month = query.getDate().getMonthValue();
        BigDecimal[] kValues = {
                params.getK1(), params.getK2(), params.getK3(), params.getK4(),
                params.getK5(), params.getK6(), params.getK7(), params.getK8(),
                params.getK9(), params.getK10(), params.getK11(), params.getK12()
        };

        BigDecimal k = kValues[month - 1];
        return k != null ? k : BigDecimal.ZERO;
    }

}
