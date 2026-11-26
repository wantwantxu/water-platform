package com.bixww.duty.service;

import com.bixww.duty.dto.NotifyParamsDTO;
import com.bixww.duty.dto.NotifyResponseDTO;

/**
 * 告警通知发送服务接口。
 */
public interface SsWarnNotifyService {

    /**
     * 发送告警通知。
     *
     * @param notifyParamsDTO 告警及通知目标参数
     * @return 发送结果
     */
    NotifyResponseDTO send(NotifyParamsDTO notifyParamsDTO);

    /**
     * 人工语音通知：仅传告警日志 ID，后端从日志补齐语音参数后拨打。
     *
     * @param warnLogId 告警日志 ID
     * @return 发送结果
     */
    NotifyResponseDTO sendManualVoice(Integer warnLogId);
}
