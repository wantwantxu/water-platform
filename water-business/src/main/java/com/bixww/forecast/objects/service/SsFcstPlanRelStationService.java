package com.bixww.forecast.objects.service;

import com.bixww.forecast.objects.dto.FcstObjectsBoundaryDto;
import com.bixww.forecast.objects.dto.FcstObjectsRelStcdMeanDto;
import com.bixww.forecast.objects.dto.FcstPlanRelStationDto;
import com.bixww.forecast.objects.dto.FcstPlanRelStationUniqueKey;
import com.bixww.forecast.objects.model.SsFcstPlanRelStation;
import com.bixww.forecast.objects.model.SsFcstObjectsBoundary;
import com.bixww.forecast.objects.query.AddPlanRelStationQuery;
import org.geotools.api.referencing.FactoryException;

import java.io.IOException;
import java.util.List;

public interface SsFcstPlanRelStationService {

    /**
     * 保存
     */
    int save(AddPlanRelStationQuery addPlanRelStationQuery);

    /**
     * 保存
     */
    int save(List<SsFcstPlanRelStation> ssStationList);

    int delete(FcstPlanRelStationUniqueKey fcstPlanRelStationUniqueKey);
    /**
     * 保存
     */
    int save(FcstPlanRelStationDto fcstPlanRelStationDto);

    int save(FcstPlanRelStationUniqueKey fcstPlanRelStationUniqueKey, List<FcstPlanRelStationDto> list);

    /**
     * 保存关联的测站及权重
     */
    int saveAll(List<SsFcstObjectsBoundary> list) throws IOException, FactoryException;

    /**
     * 获取所有
     */
    List<SsFcstPlanRelStation> list(String objectsId);

    /**
     * 获取所有
     */
    List<SsFcstPlanRelStation> list(String hygroId, String stcd);

    /**
     * 获取所有关联
     */
    List<FcstPlanRelStationDto> listRelStcd(String objectsId, Integer modelId);

    /**
     * 获取关联站点的算术平均降雨量
     */
    List<FcstObjectsRelStcdMeanDto> listDrp(String hygroId, String stm, String etm);

    int updateWeight(List<FcstObjectsBoundaryDto> fcstObjectsBoundaryDtoList) throws IOException;

    List<SsFcstPlanRelStation> calculateWeight(List<FcstObjectsBoundaryDto> fcstObjectsBoundaryDtoList) throws IOException;

    List<FcstObjectsBoundaryDto> getRelStcd(List<SsFcstObjectsBoundary> ssFcstObjectsBoundaryList) throws IOException, FactoryException;

    List<FcstObjectsBoundaryDto> saveRelNearStcd(List<SsFcstObjectsBoundary> ssFcstObjectsBoundaryList) throws IOException;
}
