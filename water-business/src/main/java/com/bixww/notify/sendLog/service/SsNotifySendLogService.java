package com.bixww.notify.sendLog.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.bixww.notify.sendLog.dto.NotifyTarget;
import com.bixww.notify.sendLog.model.SsNotifySendLog;
import com.bixww.notify.sendLog.vo.NotifySendLogQuery;

/**
 * 消息通知记录;(ss_notify_send_log)表服务接口
 * @date : 2025-6-26
 */
public interface SsNotifySendLogService {

    /**
     * 检测是否可以发送短信
     * @return
     */
    public boolean canSend(NotifyTarget notifyTarget);

    public boolean canSend(NotifyTarget notifyTarget, int minutes);

    /**
     * 按规则级别检查是否可以发送：在时间窗口内发送次数是否未超过上限
     *
     * @param ruleId            通知规则ID
     * @param warnType          告警类型
     * @param repeatWindowMinutes 时间窗口（分钟）
     * @param maxNotifyCount    最大通知次数
     * @return true 表示可以发送
     */
    boolean canSendByRuleLimit(Integer ruleId, String warnType, int repeatWindowMinutes, int maxNotifyCount);

    public int updateSendStatus(Integer id, String sendStatus);

    /**
     * 修改
     * @param ssNotifySendLog   修改实体
     * @return
     */
    public int update(SsNotifySendLog ssNotifySendLog);

    /**
     * 通过ID查询单条数据
     *
     * @param outId  与第三方平台交互的ID
     * @return 实例对象
     */
    SsNotifySendLog getByOutId(String outId);

    /**
     * 通过ID查询单条数据
     *
     * @param undefinedId 主键
     * @return 实例对象
     */
    SsNotifySendLog get(String undefinedId);

    /**
     * 分页查询
     *
     * @return
     */
    IPage<SsNotifySendLog> listPage(NotifySendLogQuery query);
    /**
     * 新增数据
     *
     * @param ssNotifySendLog 实例对象
     * @return 实例对象
     */
    SsNotifySendLog save(SsNotifySendLog ssNotifySendLog);
    /**
     * 通过主键删除数据
     *
     * @param undefinedId 主键
     * @return 是否成功
     */
    boolean deleteById(String undefinedId);

    /**
     * 查询到期的待通知记录
     */
    java.util.List<SsNotifySendLog> listDuePending(int limit);

    /**
     * 取消单条待通知记录
     */
    int cancelPending(Integer id);

    /**
     * 取消指定告警下所有待通知记录
     */
    int cancelPendingByWarnLogId(Integer warnLogId);

    int cancelPendingByWarnLogIdAndRuleId(Integer warnLogId, Integer notifyRuleId);
}