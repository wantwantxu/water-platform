package com.bixww.notify.api.v1.service;

import com.bixww.notify.api.v1.dto.NotifyRuleRequest;

/**
 * 通知升级调度服务接口。
 * <p>
 * 管理多级通知的待发送队列：当前级别发送成功后创建下一级待通知记录，
 * 到期后由定时任务触发发送。
 * </p>
 */
public interface NotifyEscalationService {

    /**
     * 当前级别发送成功后，为下一级别创建待通知记录。
     *
     * @param request   通知请求
     * @param sentLevel 已发送成功的级别
     */
    void scheduleNextLevel(NotifyRuleRequest request, int sentLevel);

    /**
     * 处理所有到期的待通知记录。
     */
    void processDuePending();

    /**
     * 取消指定告警下的所有待通知记录。
     *
     * @param warnLogId 告警日志 ID
     * @return 取消条数
     */
    int cancelPendingByWarnLogId(Integer warnLogId);

    /**
     * 取消单条待通知记录。
     *
     * @param pendingId 待通知记录 ID
     * @return 取消条数
     */
    int cancelPending(Integer pendingId);
}
