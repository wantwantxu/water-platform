package com.bixww.ss.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.listener.PageReadListener;
import com.bixww.ss.convert.SsSparePartsInfoConvert;
import com.bixww.ss.dto.SsHexinzhouislandInfoDto;
import com.bixww.ss.dto.SsSparePartsInfoDto;
import com.bixww.ss.mapper.SsSparePartsInfoMapper;
import com.bixww.ss.model.SsHexinzhouislandInfo;
import com.bixww.ss.model.SsSparePartsInfo;
import com.bixww.ss.query.SsBpbjQuery;
import com.bixww.ss.query.SsQuery;
import com.bixww.ss.service.SsSparePartsInfoServive;
import com.bixww.sl.model.StSoilchB;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class SsSparePartsInfoServiceImpl implements SsSparePartsInfoServive {

    @Autowired
    private SsSparePartsInfoMapper mapper;


    @Override
    public List<SsSparePartsInfo> list(SsBpbjQuery query) {
        return mapper.list(query);
    }

    @Override
    public int save(SsSparePartsInfoDto ssSparePartsInfoDto) {
        return mapper.insert(SsSparePartsInfoConvert.INSTANCE.convert(ssSparePartsInfoDto));
    }

    @Override
    public int delete(SsBpbjQuery query) {
        return mapper.deleteById(query.getId());
    }

    @Override
    public int update(SsSparePartsInfoDto ssSparePartsInfoDto) {
        return mapper.updateById(SsSparePartsInfoConvert.INSTANCE.convert(ssSparePartsInfoDto));
    }

    @Override
    public int deleteMultiple(ArrayList<String> ruleList) {
        return mapper.deleteMultiple(ruleList);
    }

    @Override
    public void exportData(HttpServletResponse response, SsBpbjQuery query) {
        //设置下载信息
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
        String fileName = "SsSparePartsInfo";
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        //查询数据库
        List<SsSparePartsInfo> list = mapper.list(query);
        //调用方法进行写操作
        try {
            EasyExcel.write(response.getOutputStream(), SsSparePartsInfoDto.class).sheet("SsSparePartsInfo")
                    .doWrite(list);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> importData(MultipartFile file) {
        //储存返回失败条数成功条数的map集合
        Map<String,Object> ids = new HashMap<>();
        //记录name相同的数据
        List<SsSparePartsInfo> delSsSparePartsInfo = new ArrayList<>();
        AtomicInteger successCount = new AtomicInteger();
        try (InputStream inputStream = file.getInputStream()) {
            EasyExcel.read(inputStream,SsSparePartsInfo.class, new PageReadListener<SsSparePartsInfo>(dataList->{
                // 拿到数据库中所有的数据
                List<SsSparePartsInfo> ssSparePartsInfos = mapper.selectList(null);
                for (int i = 0; i < ssSparePartsInfos.size(); i++) {
                    String name1= ssSparePartsInfos.get(i).getName();

                    for (int j = 0; j < dataList.size(); j++) {
                        String name2 = dataList.get(j).getName();
                        if (Objects.equals(name1, name2)){
                            delSsSparePartsInfo.add(dataList.remove(j));
                            j--;
                        }
                    }
                }
                for(SsSparePartsInfo ssSparePartsInfo: dataList){
                    int count = mapper.insert(ssSparePartsInfo);
                    successCount.addAndGet(count);
                }
            })).sheet().doRead();
        } catch (IOException e) {
            throw new IllegalStateException("备件导入文件读取失败", e);
        }
        ids.put("failCount", delSsSparePartsInfo.size());
        ids.put("failList", delSsSparePartsInfo);
        return ids;
    }
}
