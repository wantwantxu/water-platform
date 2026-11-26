package com.bixww.notify.sendLog.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.bixww.notify.sendLog.model.SsNotifySendLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

 /**
 * 消息通知记录;(ss_notify_send_log)表数据库访问层
 * @author : http://www.chiner.pro
 * @date : 2025-6-26
 */
@Mapper
public interface SsNotifySendLogMapper extends BaseMapper<SsNotifySendLog>{
    /** 
     * 分页查询指定行数据
     *
     * @param page 分页参数
     * @param wrapper 动态查询条件
     * @return 分页对象列表
     */
    IPage<SsNotifySendLog> listByPage(IPage<SsNotifySendLog> page , @Param(Constants.WRAPPER) Wrapper<SsNotifySendLog> wrapper);
}