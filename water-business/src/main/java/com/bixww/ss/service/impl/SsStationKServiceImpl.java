package com.bixww.ss.service.impl;
import com.alibaba.excel.EasyExcel;
import com.bixww.ss.dto.SsStationKDto;
import com.bixww.ss.mapper.SsStcdKMapper;
import com.bixww.ss.model.SsStationK;
import com.bixww.ss.query.SsStcdQuery;
import com.bixww.ss.service.SsStationKService;
import com.bixww.xcommon.util.CollectionUtils;
import com.bixww.xcommon.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Service
public class SsStationKServiceImpl implements SsStationKService {

    @Autowired
    private SsStcdKMapper mapper;


    @Override
    public List<SsStationK> list(SsStcdQuery query) {
        if (StringUtils.isNotBlank(query.getTm()) && query.getTm().length() > 8) {
            query.setTm(query.getTm().substring(1,8));
        }
        return mapper.list(query);
    }

    @Override
    public Integer updateSsStcdK(SsStationK ssStcdK) {
        return mapper.updateById(ssStcdK);
    }


    @Override
    public int delete(SsStcdQuery query) {
        return mapper.deleteById(query.getId());
    }


    @Override
    public Integer insert(SsStationK ssStcdK) {
        SsStcdQuery query=new SsStcdQuery();
        query.setStcd(ssStcdK.getStcd());
        List<SsStationK> list=list(query);
        if(CollectionUtils.isNotEmpty(list)){
            SsStationK ssStationK=list.get(0);
            if(!Objects.equals(ssStationK.getMaxValue(), ssStcdK.getMaxValue())){
                return 500;
            }
        }
        return mapper.insert(ssStcdK);
    }

    @Override
    public void exportData(HttpServletResponse response, SsStcdQuery query) {
        //设置下载信息
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
        String fileName = "SsStationK";
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        //查询数据库
        List<SsStationK> list= mapper.list(query);
        Collections.sort(list,(a, b)->{
            return  Integer.parseInt(a.getId()) -Integer.parseInt(b.getId());
        });
        //调用方法进行写操作
        try {
            EasyExcel.write(response.getOutputStream(),SsStationKDto.class).sheet("SsStationK")
                    .doWrite(list);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}
