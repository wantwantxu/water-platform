package com.bixww.forecast.giuh.service.impl;

import com.bixww.forecast.giuh.mapper.RiverNetMapper;
import com.bixww.forecast.giuh.model.RiverNet;
import com.bixww.forecast.giuh.service.RiverNetService;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RiverNetServiceImpl implements RiverNetService {
    @Autowired
    private RiverNetMapper riverNetMapper;

    @Override
    public List<RiverNet> list(String objectsId) {
        return riverNetMapper.list(objectsId, null);
    }

    @Override
    public void saveOrUpdate(String objectsId, List<RiverNet> riverNetList) {
        // 先删除，用于 删减 河网级数的情况出现时
        riverNetMapper.delete(new QueryWrapperX<RiverNet>().eqIfPresent("objects_id", objectsId));
        for(RiverNet riverNet : riverNetList){
            List<RiverNet> list = riverNetMapper.list(objectsId, riverNet.getRiverNetLevel());
            if(CollectionUtils.isNotEmpty(list)){
                RiverNet exist = list.get(0);
                exist.setAreaRate(riverNet.getAreaRate());
                exist.setAvgCatchmentArea(riverNet.getAvgCatchmentArea());
                exist.setAvgLength(riverNet.getAvgLength());
                exist.setAreaRate(riverNet.getAreaRate());
                exist.setRiverLengthRate(riverNet.getRiverLengthRate());
                exist.setRiverNum(riverNet.getRiverNum());
                exist.setRiverNumRate(riverNet.getRiverNumRate());
                exist.setTotalCatchmentArea(riverNet.getTotalCatchmentArea());
                exist.setTotalLength(riverNet.getTotalLength());
                riverNetMapper.updateById(exist);
            }else{
                riverNet.setObjectsId(objectsId);
                riverNetMapper.insert(riverNet);
            }
        }
    }
}
