package com.bixww.sl.service.impl;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.listener.PageReadListener;
import com.bixww.sl.convert.StEstatRConvert;
import com.bixww.sl.dto.StDayevRDto;
import com.bixww.sl.dto.StEstatRDto;
import com.bixww.sl.mapper.StEstartRMapper;
import com.bixww.sl.model.StDayevR;
import com.bixww.sl.model.StEstatR;
import com.bixww.sl.query.StQuery;
import com.bixww.sl.service.StEstatRService;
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
public class StEstatRServiceImpl implements StEstatRService {

    @Autowired
    private StEstartRMapper stEstartRMapper;

    @Override
    public List<StEstatR> list(StQuery queryParam) {
        return stEstartRMapper.list(queryParam);
    }

    @Override
    public int deleteById(StQuery queryParam) {
        return stEstartRMapper.deleteById(queryParam.getStcd());
    }

    @Override
    public int deleteMultiple(ArrayList<String> stcdList) {
        return stEstartRMapper.deleteMultiple(stcdList);
    }

    @Override
    public int insert(StEstatRDto stEstatRDto) {
        return stEstartRMapper.insert(StEstatRConvert.INSTANCE.convert(stEstatRDto));
    }

    @Override
    public int update(StEstatRDto stEstatRDto) {
        return stEstartRMapper.updateById(StEstatRConvert.INSTANCE.convert(stEstatRDto));
    }

    @Override
    public void exportData(HttpServletResponse response, StQuery query) {
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
        String fileName = "stestatr";
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        //查询数据库
        List<StEstatR> list = stEstartRMapper.list(query);
        //调用方法进行写操作
        try {
            EasyExcel.write(response.getOutputStream(), StEstatRDto.class).sheet("stestatr")
                    .doWrite(list);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Map<String, Object> importData(MultipartFile file) {
        //储存返回失败条数成功条数的map集合
        Map<String,Object> ids = new HashMap<>();
        //记录stcd和日期和sttdrcd同时相同的数据
        List<StEstatR> delStEstatR = new ArrayList<>();
        try {
            EasyExcel.read(file.getInputStream(),StEstatR.class, new PageReadListener<StEstatR>(dataList->{
                // 拿到数据库中所有的数据
                List<StEstatR> stEstatRS = stEstartRMapper.selectList(null);
                for (int i = 0; i < stEstatRS.size(); i++) {

                    String stcd = stEstatRS.get(i).getStcd().trim();
                    long time = stEstatRS.get(i).getIdtm().getTime();
                    String sttdrcd = stEstatRS.get(i).getSttdrcd();

                    for (int j = 0; j < dataList.size(); j++) {

                        String stcd1 = dataList.get(j).getStcd();
                        long time1 = dataList.get(j).getIdtm().getTime();
                        String sttdrcd1 = dataList.get(j).getSttdrcd();

                        if (stcd.equals(stcd1) && time == time1 && sttdrcd.equals(sttdrcd1)){
                            delStEstatR.add(dataList.remove(j));
                            j--;
                        }
                    }
                }
                int successCount = 0;
                for(StEstatR stEstatR: dataList){
                    int count = stEstartRMapper.insert(stEstatR);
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
