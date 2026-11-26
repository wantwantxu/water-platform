package com.bixww.duty.dao;

import com.bixww.duty.dto.StationWithWarnTypesDTO;
import com.bixww.duty.dto.WarnLogAndStationInfoDTO;
import com.bixww.duty.model.SsWarnLog;
import com.bixww.duty.query.WarnLogQuery;
import com.bixww.xcommon.vo.IPage;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;


public interface SsWarnLogDao {
    /**
     * 查询
     */
    int batchInsert(List<SsWarnLog> list);
    IPage<WarnLogAndStationInfoDTO> listWithStationInfo(IPage<WarnLogAndStationInfoDTO> page,@Param("query") WarnLogQuery query);

    /**
     * 按测站分组统计报警数量
     */
    List<Map<String, Object>> listWarnCountByTypeAndStation(WarnLogQuery query);

    /**
     * 按报警类型分组统计报警数量
     */
    List<Map<String, Object>> listCountByWarnType(WarnLogQuery query);


    /**
     * 得到每个测站报警数量列表
     * @return
     */
    List<StationWithWarnTypesDTO> listStationsWithWarnTypes(WarnLogQuery query);
}
