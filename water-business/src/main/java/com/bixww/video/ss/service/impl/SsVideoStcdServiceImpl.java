package com.bixww.video.ss.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bixww.video.ss.dao.SsVideoStcdDao;
import com.bixww.video.ss.mapper.SsVideoStcdMapper;
import com.bixww.video.ss.model.SsVideoStcd;
import com.bixww.video.ss.query.SsVideoQuery;
import com.bixww.video.ss.service.SsVideoStcdService;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SsVideoStcdServiceImpl implements SsVideoStcdService {

    @Autowired
    private SsVideoStcdMapper ssVideoStcdMapper;

    @Override
    public SsVideoStcd list(SsVideoQuery query) {
        QueryWrapperX<SsVideoStcd> queryQueryWrapper = new QueryWrapperX<>();
        queryQueryWrapper.eqIfPresent("stcd",query.getStcd());
        return ssVideoStcdMapper.selectOne(queryQueryWrapper);
    }

    @Override
    public Integer update(SsVideoQuery query) {
        SsVideoStcd ssVideoStcd = new SsVideoStcd();
        int count = 0;
        List<String> indexCodeList = query.getIndexCodeList();
        for (String s : indexCodeList) {
            List<SsVideoStcd> list = ssVideoStcdMapper.select(s);
                if(list.size()==0){
                    ssVideoStcd.setStcd(query.getStcd());
                    ssVideoStcd.setStnm(query.getStnm());
                    ssVideoStcd.setIndexCode(s);
                    count = ssVideoStcdMapper.insert(ssVideoStcd);
                }
        }
        return count;
    }

    @Override
    public Integer delete(SsVideoQuery query) {
        int count = 0;
        List<String> indexCodeList = query.getIndexCodeList();
        for (String indexCode : indexCodeList) {
            List<SsVideoStcd> list = ssVideoStcdMapper.select(indexCode);
            for (SsVideoStcd ssVideoStcd : list) {
                count = ssVideoStcdMapper.delete(new QueryWrapper<>(ssVideoStcd));
            }
        }
        return count;
    }
}
