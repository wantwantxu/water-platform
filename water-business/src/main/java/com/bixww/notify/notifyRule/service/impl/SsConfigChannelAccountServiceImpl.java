package com.bixww.notify.notifyRule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.notify.notifyRule.mapper.SsConfigChannelAccountMapper;
import com.bixww.notify.notifyRule.model.SsConfigChannelAccount;
import com.bixww.notify.notifyRule.service.SsConfigChannelAccountService;
import com.bixww.xcommon.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SsConfigChannelAccountServiceImpl implements SsConfigChannelAccountService {

    private static final Integer STATUS_ENABLED = 1;

    @Autowired
    private SsConfigChannelAccountMapper mapper;

    @Override
    public List<SsConfigChannelAccount> list() {
        LambdaQueryWrapper<SsConfigChannelAccount> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(SsConfigChannelAccount::getChannelType)
                .orderByDesc(SsConfigChannelAccount::getStatus)
                .orderByDesc(SsConfigChannelAccount::getId);
        return mapper.selectList(wrapper);
    }

    @Override
    public List<SsConfigChannelAccount> listEnabled(String channelType) {
        LambdaQueryWrapper<SsConfigChannelAccount> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SsConfigChannelAccount::getChannelType, channelType)
                .eq(SsConfigChannelAccount::getStatus, STATUS_ENABLED);
        return mapper.selectList(wrapper);
    }

    @Override
    public int save(SsConfigChannelAccount account) {
        if (account.getStatus() == null) {
            account.setStatus(STATUS_ENABLED);
        }
        return mapper.insert(account);
    }

    @Override
    public int update(SsConfigChannelAccount account) {
        return mapper.updateById(account);
    }

    @Override
    public int delete(Integer id) {
        return mapper.deleteById(id);
    }

    @Override
    public int updateStatus(Integer id, Integer status) {
        SsConfigChannelAccount account = new SsConfigChannelAccount();
        account.setId(id);
        account.setStatus(status);
        return mapper.updateById(account);
    }
}
