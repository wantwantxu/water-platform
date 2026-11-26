package com.bixww.forecast.objects.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.objects.model.SsFcstPlanResults;
import com.bixww.forecast.objects.query.FcstPlanResultsQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.DateUtils;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

public interface SsFcstPlanResultsMapper extends BaseMapper<SsFcstPlanResults> {

    // SsFcstPlanResultsMapper.java  （把你原来的三个default删掉，只留这一个）
    default int delete(Integer planId, Integer modelId, String objectsId, LocalDateTime geTm) {
        QueryWrapper<SsFcstPlanResults> wrapper = new QueryWrapperX<SsFcstPlanResults>()
                .eqIfPresent("plan_id", planId)
                .eqIfPresent("model_id", modelId)
                .eqIfPresent("objects_id", objectsId);

        if (geTm != null) {
            wrapper.ge("tm", DateUtils.toDate(geTm));  // >= 起报时间（滚动预报最常用）
        }

        return delete(wrapper);
    }

    default List<SsFcstPlanResults> list(String objectsId) {
        QueryWrapper<SsFcstPlanResults> queryWrapperX = new QueryWrapperX<SsFcstPlanResults>().eqIfPresent("objects_id", objectsId).orderByAsc("tm");
        return selectList(queryWrapperX);
    }

    default Long exists(Integer planId, Integer modelId, String objectsId, LocalDateTime tm) {
        QueryWrapper<SsFcstPlanResults> queryWrapperX = new QueryWrapperX<SsFcstPlanResults>()
                .eq("model_id", modelId)
                .eq("plan_id", planId)
                .eq("objects_id", objectsId)
                .eq("tm", DateUtils.toDate(tm));
        return selectCount(queryWrapperX);
    }

    default List<SsFcstPlanResults> list(FcstPlanResultsQuery query) {
        String objectsId = query.getObjectsId();
        Integer modelId = query.getModelId();
        Integer planId = query.getPlanId();
        LocalDateTime stm = query.getStm();
        LocalDateTime etm = query.getEtm();
        QueryWrapper<SsFcstPlanResults> queryWrapperX = new QueryWrapperX<SsFcstPlanResults>()
                .eqIfPresent("model_id", modelId)
                .eqIfPresent("plan_id", planId)
                .eqIfPresent("objects_id", objectsId)
                .between("tm", stm, etm)
                .orderByAsc("tm");
        return selectList(queryWrapperX);
    }

    default SsFcstPlanResults listByObjectsIdAndTm(String objectsId, Date tm) {
        Date start = new Date(tm.getTime() / 1000 * 1000); // 去掉毫秒
        Date end = new Date(start.getTime() + 1000);       // 往后推 1 秒

        QueryWrapper<SsFcstPlanResults> queryWrapperX = new QueryWrapperX<SsFcstPlanResults>()
                .eqIfPresent("objects_id", objectsId)
                .ge("tm", start)
                .lt("tm", end);

        return selectOne(queryWrapperX);
    }
}