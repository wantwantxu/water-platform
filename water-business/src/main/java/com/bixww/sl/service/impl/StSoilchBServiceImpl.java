package com.bixww.sl.service.impl;


import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.listener.PageReadListener;
import com.bixww.sl.convert.StSoilchBConvert;
import com.bixww.sl.dto.StSoilchBDto;
import com.bixww.sl.mapper.StSoilchBMapper;
import com.bixww.sl.model.StSoilchB;
import com.bixww.sl.query.StQuery;
import com.bixww.sl.service.StSoilchBService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StSoilchBServiceImpl implements StSoilchBService {

    @Autowired
    private StSoilchBMapper stSoilchBMapper;

    @Override
    public List<StSoilchB> list(StQuery queryParam) {
        return stSoilchBMapper.list(queryParam);
    }

    @Override
    public int deleteById(StQuery queryParam) {
        return stSoilchBMapper.deleteById(queryParam.getStcd());
    }

    @Override
    public int deleteMultiple(ArrayList<String> stcdList) {
        return stSoilchBMapper.deleteMultiple(stcdList);
    }

    @Override
    public int insert(StSoilchBDto stSoilchBDto) {
        return stSoilchBMapper.insert(StSoilchBConvert.INSTANCE.convert(stSoilchBDto));
    }

    @Override
    public int update(StSoilchBDto stSoilchBDto) {
        return stSoilchBMapper.updateById(StSoilchBConvert.INSTANCE.convert(stSoilchBDto));
    }

    @Override
    public void exportData(HttpServletResponse response, StQuery query) {
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
        String fileName = "stsoilchb";
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        //查询数据库
        List<StSoilchB> list = stSoilchBMapper.list(query);
        //调用方法进行写操作
        try {
            EasyExcel.write(response.getOutputStream(), StSoilchBDto.class).sheet("stsoilchb")
                    .doWrite(list);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Map<String, Object> importData(MultipartFile file) {
        //储存返回失败条数成功条数的map集合
        Map<String,Object> ids = new HashMap<>();
        //记录stcd相同的数据
        List<StSoilchB> delStEstatR = new ArrayList<>();
        try {
            EasyExcel.read(file.getInputStream(),StSoilchB.class, new PageReadListener<StSoilchB>(dataList->{
                // 拿到数据库中所有的数据
                List<StSoilchB> stSoilch = stSoilchBMapper.selectList(null);
                for (int i = 0; i < stSoilch.size(); i++) {
                    String stcd = stSoilch.get(i).getStcd().trim();

                    for (int j = 0; j < dataList.size(); j++) {
                        String stcd1 = dataList.get(j).getStcd();
                        if (stcd.equals(stcd1)){
                            delStEstatR.add(dataList.remove(j));
                            j--;
                        }
                    }
                }
                int successCount = 0;
                for(StSoilchB stSoilchB: dataList){
                    int count = stSoilchBMapper.insert(stSoilchB);
                    successCount += count;
                }
                ids.put("successCount",successCount);
                ids.put("failCount",delStEstatR.size());
                ids.put("failList",delStEstatR);
            })).sheet().doRead();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return ids;
    }
}
