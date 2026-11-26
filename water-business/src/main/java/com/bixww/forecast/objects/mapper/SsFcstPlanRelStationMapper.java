package com.bixww.forecast.objects.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.objects.model.SsFcstPlanRelStation;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface SsFcstPlanRelStationMapper extends BaseMapper<SsFcstPlanRelStation> {

    default int update(SsFcstPlanRelStation ssFcstPlanRelStation) {
        String objectsId = ssFcstPlanRelStation.getObjectsId();
        String stcd = ssFcstPlanRelStation.getStcd();
        QueryWrapperX<SsFcstPlanRelStation> queryWrapperX = new QueryWrapperX<SsFcstPlanRelStation>().eqIfPresent("objects_id", objectsId).eqIfPresent("stcd", stcd);
        return update(ssFcstPlanRelStation, queryWrapperX);
    }

    default List<SsFcstPlanRelStation> list(String objectsId) {
        QueryWrapperX<SsFcstPlanRelStation> queryWrapperX = new QueryWrapperX<SsFcstPlanRelStation>().eqIfPresent("objects_id", objectsId).orderBy("stcd","asc");
        return selectList(queryWrapperX);
    }

    default List<SsFcstPlanRelStation> list(String objectsId, Integer modelId) {
        QueryWrapperX<SsFcstPlanRelStation> queryWrapperX = new QueryWrapperX<SsFcstPlanRelStation>().eqIfPresent("objects_id", objectsId).eqIfPresent("model_id", modelId).orderBy("stcd","asc");
        return selectList(queryWrapperX);
    }

    default List<SsFcstPlanRelStation> list(String objectsId, String stcd) {
        QueryWrapperX<SsFcstPlanRelStation> queryWrapperX = new QueryWrapperX<SsFcstPlanRelStation>().eqIfPresent("objects_id", objectsId).eqIfPresent("stcd", stcd);
        return selectList(queryWrapperX);
    }
}
