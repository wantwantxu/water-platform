package com.bixww.notify.notifyRule.service;

import com.bixww.notify.notifyRule.model.SsConfigChannelAccount;

import java.util.List;

public interface SsConfigChannelAccountService {

    /** 查询全部渠道账号 */
    List<SsConfigChannelAccount> list();

    /** 查询某渠道类型下所有启用的账号 */
    List<SsConfigChannelAccount> listEnabled(String channelType);

    int save(SsConfigChannelAccount account);

    int update(SsConfigChannelAccount account);

    int delete(Integer id);

    int updateStatus(Integer id, Integer status);
}
