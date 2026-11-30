package com.bixww.sl.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.listener.PageReadListener;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bixww.xcommon.util.StringUtils;
import com.bixww.sl.convert.StDayevRConvert;
import com.bixww.sl.dto.StDayevRDto;
import com.bixww.sl.mapper.StDayevRMapper;
import com.bixww.sl.model.StDayevR;
import com.bixww.sl.query.StQuery;
import com.bixww.sl.service.StDayevRService;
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
public class StDayevRServiceImpl implements StDayevRService {


    @Autowired
    private StDayevRMapper stDayevRMapper;

    @Override
    public List<StDayevR> list(StQuery queryParam) {
        return stDayevRMapper.list(queryParam);
    }

    @Override
    public int deleteById(StQuery queryParam) {
        QueryWrapper<StDayevR> wrapper = new QueryWrapper<>();
        wrapper.eq("stcd", queryParam.getStcd());
        if (StringUtils.isNotBlank(queryParam.getTm())) {
            wrapper.apply("tm = CAST({0} AS timestamp)", queryParam.getTm());
        }
        return stDayevRMapper.delete(wrapper);
    }

    @Override
    public int deleteMultiple(ArrayList<String> stcdList) {
        return stDayevRMapper.deleteMultiple(stcdList);
    }

    @Override
    public int insert(StDayevRDto stDayevRDto) {
        return stDayevRMapper.insert(StDayevRConvert.INSTANCE.convert(stDayevRDto));
    }

    @Override
    public int update(StDayevRDto stDayevRDto) {
        return stDayevRMapper.updateById(StDayevRConvert.INSTANCE.convert(stDayevRDto));
    }


    @Override
    public void exportData(HttpServletResponse response, StQuery query) {
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
        String fileName = "stdayev";
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        //查询数据库
        List<StDayevR> list = stDayevRMapper.list(query);
        //调用方法进行写操作
        try {
            EasyExcel.write(response.getOutputStream(), StDayevRDto.class).sheet("stdayev")
                    .doWrite(list);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Map<String, Object> importData(MultipartFile file) {
        //存储返回失败条数成功条数的map集合
        Map<String,Object> ids = new HashMap<>();
        //记录stcd和日期同时相同的数据
        List<StDayevR> reStDayevR = new ArrayList<>();

        try {
            EasyExcel.read(file.getInputStream(), StDayevR.class, new PageReadListener<StDayevR>(dataList -> {
                //拿到数据库中的所有数据
                List<StDayevR> stDayevRS = stDayevRMapper.selectList(null);
                for (int i = 0; i < stDayevRS.size(); i++) {
                    //数据库中数据的所有stcd
                    String stcd = stDayevRS.get(i).getStcd().trim();
                    //数据库中所有日期的时间毫秒数
                    long time = stDayevRS.get(i).getTm().getTime();
                    //stcd与time不能同时与对象的数据相同
                    for (int j = 0; j < dataList.size(); j++) {
                        if (stcd.equals(dataList.get(j).getStcd()) && time == dataList.get(j).getTm().getTime()){
                            reStDayevR.add(dataList.remove(j));
                            j--;
                        }
                    }

                }
                int successCount = 0;
                for (StDayevR stDayevR: dataList) {
                    int count = stDayevRMapper.insert(stDayevR);
                    successCount += count;
                }
                ids.put("successCount",successCount);
                ids.put("failCount",reStDayevR.size());
                ids.put("failList",reStDayevR);
//                ids.put("idRepeatList",delststDayevRS);
//                ids.put("idRepeatCount",delststDayevRS.size());
            })).sheet().doRead();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return ids;
    }
}
