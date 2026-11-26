package com.bixww.forecast.objects.dao;


import com.bixww.forecast.objects.dto.FcstObjectsRelStcdMeanDto;
import com.bixww.forecast.objects.dto.FcstPlanRelStationDto;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SsFcstPlanRelStationDao {
    int batchInsert(@Param("objectsId") String objectsId, @Param("planId") Integer planId,@Param("modelId") Integer modelId, @Param("list") List<FcstPlanRelStationDto> relStationDtos);

    List<FcstPlanRelStationDto> listRelStcd(@Param("objectsId") String objectsId, @Param("modelId")  Integer modelId);

    List<FcstObjectsRelStcdMeanDto> listDrp(@Param("hygroId") String riverBasinId, @Param("stm") String stm, @Param("etm") String etm);
}
