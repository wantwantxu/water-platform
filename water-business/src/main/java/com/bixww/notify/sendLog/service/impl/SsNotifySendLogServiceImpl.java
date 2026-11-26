package com.bixww.notify.sendLog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.bixww.notify.sendLog.config.NotifySendStatusEnum;
import com.bixww.notify.sendLog.dto.NotifyTarget;
import com.bixww.notify.sendLog.mapper.SsNotifySendLogMapper;
import com.bixww.notify.sendLog.model.SsNotifySendLog;
import com.bixww.notify.sendLog.service.SsNotifySendLogService;
import com.bixww.notify.sendLog.vo.NotifySendLogQuery;
import com.bixww.xcommon.util.CollectionUtils;
import com.bixww.xcommon.util.StringUtils;
import com.bixww.xcommon.vo.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 消息通知记录;(ss_notify_send_log)表服务实现类
 * @date : 2025-6-26
 */
@Service
public class SsNotifySendLogServiceImpl implements SsNotifySendLogService {
    @Autowired
    private SsNotifySendLogMapper ssNotifySendLogMapper;

    @Override
    public boolean canSend(NotifyTarget notifyTarget) {
        return canSend(notifyTarget, 30);
    }

     @Override
     public boolean canSend(NotifyTarget notifyTarget, int minutes) {
         LocalDateTime cutoff = LocalDateTime.now().minus(Duration.ofMinutes(minutes));
         QueryWrapper<SsNotifySendLog> wrapper = new QueryWrapper<>();
         wrapper.eq("target", notifyTarget.getPhone())
                 .eq("notify_method", notifyTarget.getNotifyMethod())
                 .eq("business_key", notifyTarget.getWarnType())
                 // 通用时间比较方案
                 .apply("send_time > {0}", cutoff);

         long count = ssNotifySendLogMapper.selectCount(wrapper);
         return count == 0;
     }

    @Override
    public boolean canSendByRuleLimit(Integer ruleId, String warnType, int repeatWindowMinutes, int maxNotifyCount) {
        LocalDateTime cutoff = LocalDateTime.now().minus(Duration.ofMinutes(repeatWindowMinutes));
        QueryWrapper<SsNotifySendLog> wrapper = new QueryWrapper<>();
        wrapper.eq("notify_rule_id", ruleId)
                .eq("business_key", warnType)
                .apply("send_time > {0}", cutoff);
        long count = ssNotifySendLogMapper.selectCount(wrapper);
        return count < maxNotifyCount;
    }

    @Override
    public int updateSendStatus(Integer id, String sendStatus) {
        // 创建更新条件
        UpdateWrapper<SsNotifySendLog> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id);

        // 设置更新字段
        SsNotifySendLog entity = new SsNotifySendLog();
        entity.setSendStatus(sendStatus);
        return ssNotifySendLogMapper.update(entity, updateWrapper);
    }

    @Override
    public int update(SsNotifySendLog ssNotifySendLog) {
        return ssNotifySendLogMapper.updateById(ssNotifySendLog);
    }

    @Override
    public SsNotifySendLog getByOutId(String outId) {
        // 创建更新条件
        LambdaQueryWrapper<SsNotifySendLog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SsNotifySendLog::getOutId, outId);

        return ssNotifySendLogMapper.selectOne(queryWrapper);
    }


    /**
     * 通过ID查询单条数据 
     *
     * @param undefinedId 主键
     * @return 实例对象
     */
    public SsNotifySendLog get(String undefinedId){
        return ssNotifySendLogMapper.selectById(undefinedId);
    }
    
    /**
     * 分页查询
     *
     * @return
     */
    public IPage<SsNotifySendLog> listPage(NotifySendLogQuery query){
        //1. 构建动态查询条件
        LambdaQueryWrapper<SsNotifySendLog> queryWrapper = new LambdaQueryWrapper<>();
        if(StringUtils.isNotBlank(query.getSendStatus())){
            queryWrapper.eq(SsNotifySendLog::getSendStatus, query.getSendStatus());
        }
        if(StringUtils.isNotBlank(query.getReceiveStatus())){
            queryWrapper.eq(SsNotifySendLog::getReceiveStatus, query.getReceiveStatus());
        }
        if(StringUtils.isNotBlank(query.getSendTime())){
            queryWrapper.eq(SsNotifySendLog::getSendTime, query.getSendTime());
        }
        if(StringUtils.isNotBlank(query.getTargetType())){
            queryWrapper.eq(SsNotifySendLog::getTargetType, query.getTargetType());
        }
        if(StringUtils.isNotBlank(query.getStartDate())){
            queryWrapper.ge(SsNotifySendLog::getCreateTime, query.getStartDate());
        }
        if(StringUtils.isNotBlank(query.getEndDate())){
            queryWrapper.le(SsNotifySendLog::getCreateTime, query.getEndDate());
        }
        if(CollectionUtils.isNotEmpty(query.getWarnTypeList())){
            queryWrapper.in(SsNotifySendLog::getBusinessKey, query.getWarnTypeList());
        }
        if(StringUtils.isNotBlank(query.getBusinessId())){
            queryWrapper.eq(SsNotifySendLog::getBusinessId, query.getBusinessId());
        }
        queryWrapper.orderByDesc(SsNotifySendLog::getCreateTime);
        // 分页查询
        IPage<SsNotifySendLog> page = new Page<>(query.getCurrent(), query.getSize());
        //3. 返回结果
        return ssNotifySendLogMapper.selectPage(page, queryWrapper);
    }
    
    /** 
     * 新增数据
     *
     * @param ssNotifySendLog 实例对象
     * @return 实例对象
     */
    public SsNotifySendLog save(SsNotifySendLog ssNotifySendLog){
        ssNotifySendLogMapper.insert(ssNotifySendLog);
        return ssNotifySendLog;
    }

    /** 
     * 通过主键删除数据
     *
     * @param undefinedId 主键
     * @return 是否成功
     */
    public boolean deleteById(String undefinedId){
        int total = ssNotifySendLogMapper.deleteById(undefinedId);
        return total > 0;
    }

    @Override
    public List<SsNotifySendLog> listDuePending(int limit) {
        LambdaQueryWrapper<SsNotifySendLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SsNotifySendLog::getSendStatus, NotifySendStatusEnum.PENDING)
                .le(SsNotifySendLog::getPlannedSendTime, LocalDateTime.now())
                .orderByAsc(SsNotifySendLog::getPlannedSendTime)
                .last("LIMIT " + Math.max(limit, 1));
        return ssNotifySendLogMapper.selectList(wrapper);
    }

    @Override
    public int cancelPending(Integer id) {
        if (id == null) {
            return 0;
        }
        UpdateWrapper<SsNotifySendLog> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", id)
                .eq("send_status", NotifySendStatusEnum.PENDING);
        SsNotifySendLog entity = new SsNotifySendLog();
        entity.setSendStatus(NotifySendStatusEnum.CANCELLED);
        return ssNotifySendLogMapper.update(entity, wrapper);
    }

    @Override
    public int cancelPendingByWarnLogId(Integer warnLogId) {
        if (warnLogId == null) {
            return 0;
        }
        UpdateWrapper<SsNotifySendLog> wrapper = new UpdateWrapper<>();
        wrapper.eq("business_id", String.valueOf(warnLogId))
                .eq("send_status", NotifySendStatusEnum.PENDING);
        SsNotifySendLog entity = new SsNotifySendLog();
        entity.setSendStatus(NotifySendStatusEnum.CANCELLED);
        return ssNotifySendLogMapper.update(entity, wrapper);
    }

    @Override
    public int cancelPendingByWarnLogIdAndRuleId(Integer warnLogId, Integer notifyRuleId) {
        if (warnLogId == null || notifyRuleId == null) {
            return 0;
        }
        UpdateWrapper<SsNotifySendLog> wrapper = new UpdateWrapper<>();
        wrapper.eq("business_id", String.valueOf(warnLogId))
                .eq("notify_rule_id", notifyRuleId)
                .eq("send_status", NotifySendStatusEnum.PENDING);
        SsNotifySendLog entity = new SsNotifySendLog();
        entity.setSendStatus(NotifySendStatusEnum.CANCELLED);
        return ssNotifySendLogMapper.update(entity, wrapper);
    }
}