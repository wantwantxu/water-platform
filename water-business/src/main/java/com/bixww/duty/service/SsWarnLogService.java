package com.bixww.duty.service;

import com.bixww.duty.dto.StationWithWarnTypesDTO;
import com.bixww.duty.dto.WarnLogAndStationInfoDTO;
import com.bixww.duty.model.SsWarnLog;
import com.bixww.duty.query.WarnLogQuery;
import com.bixww.xcommon.vo.IPage;

import java.util.List;
import java.util.Map;

/**
 * 告警日志服务接口。
 */
public interface SsWarnLogService {

    /**
     * 分页查询告警日志（含测站信息）。
     */
    IPage<WarnLogAndStationInfoDTO> listPage(WarnLogQuery query);

    /**
     * 更新告警处置状态。
     */
    int updateHandleStatus(Integer id, String handleStatus);

    /**
     * 更新告警通知发送状态。
     */
    int updateSendStatus(Integer id, String sendStaus);

    /**
     * 更新告警通知发送状态及目标类型。
     */
    int updateSendStatusAndTargetType(Integer id, String sendStaus, String sendTargetType);

    /**
     * 更新告警通知发送结果（状态 + 目标类型 + 失败原因）。
     * <p>成功时 failReason 传 null，会清空历史失败原因。</p>
     */
    int updateSendResult(Integer id, String sendStatus, String sendTargetType, String failReason);

    /**
     * 新增单条告警日志。
     */
    void save(SsWarnLog ssWarnLog);

    /**
     * 批量新增告警日志。
     */
    void saveAll(List<SsWarnLog> list);

    /**
     * 按告警类型统计数量。
     */
    List<Map<String, Object>> listCountByWarnType(WarnLogQuery query);

    /**
     * 按告警类型和测站统计数量。
     */
    List<Map<String, Object>> listWarnCountByTypeAndStation(WarnLogQuery query);

    /**
     * 查询各测站及其关联的告警类型列表。
     */
    List<StationWithWarnTypesDTO> listStationsWithWarnTypes(WarnLogQuery query);
}
