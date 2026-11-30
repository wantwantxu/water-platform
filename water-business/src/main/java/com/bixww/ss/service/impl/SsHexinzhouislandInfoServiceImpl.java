package com.bixww.ss.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.listener.PageReadListener;
import com.bixww.ss.convert.SsHexinzhouislandInfoConvert;
import com.bixww.ss.dao.SsHexinzhouislandInfoDao;
import com.bixww.ss.dto.SsHexinzhouislandInfoDto;
import com.bixww.ss.mapper.SsHexinzhouislandInfoMapper;
import com.bixww.ss.model.SsHexinzhouislandInfo;
import com.bixww.ss.query.SsQuery;
import com.bixww.ss.service.SsHexinzhouislandInfoService;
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
public class SsHexinzhouislandInfoServiceImpl implements SsHexinzhouislandInfoService {
    @Autowired
    private SsHexinzhouislandInfoMapper ssHexinzhouislandInfoMapper;

    @Autowired
    private SsHexinzhouislandInfoDao ssHexinzhouislandInfoDao;

    @Override
    public List<SsHexinzhouislandInfo> list(SsQuery queryParam) {
        return ssHexinzhouislandInfoMapper.list(queryParam);
    }

    @Override
    public int deleteById(SsQuery queryParam) {
        return ssHexinzhouislandInfoMapper.deleteById(queryParam.getId());
    }

    @Override
    public int deleteMultiple(ArrayList<String> ssidList) {
        int result = ssHexinzhouislandInfoMapper.deleteMultiple(ssidList);
        return result;
    }

    @Override
    public int insert(SsHexinzhouislandInfoDto ssHexinzhouislandInfoDto) {
        int result = ssHexinzhouislandInfoMapper.insert(SsHexinzhouislandInfoConvert.INSTANCE.convert(ssHexinzhouislandInfoDto));
        return result;
    }

    @Override
    public int update(SsHexinzhouislandInfoDto ssHexinzhouislandInfoDto) {
        int result = ssHexinzhouislandInfoMapper.updateById(SsHexinzhouislandInfoConvert.INSTANCE.convert(ssHexinzhouislandInfoDto));
        return result;
    }

    @Override
    public void exportData(HttpServletResponse response, SsQuery query) {
        //设置下载信息
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
        String fileName = "HexinzhouislandInfo";
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        //查询数据库
        List<SsHexinzhouislandInfo> list = ssHexinzhouislandInfoMapper.list(query);
        //调用方法进行写操作
        try {
            EasyExcel.write(response.getOutputStream(), SsHexinzhouislandInfoDto.class).sheet("HexinzhouislandInfo")
                    .doWrite(list);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String,Object> importData(MultipartFile file) {
        //存储返回失败条数成功条数的map集合
        Map<String,Object> ids = new HashMap<>();
        AtomicInteger successCount = new AtomicInteger();
        ArrayList<String> idList = new ArrayList<>();
        ArrayList<String> delSsHexinzhouislandInfos = new ArrayList<>();
        try (InputStream inputStream = file.getInputStream()) {
            List<SsHexinzhouislandInfo> existing = ssHexinzhouislandInfoMapper.selectList(null);
            EasyExcel.read(inputStream, SsHexinzhouislandInfo.class, new PageReadListener<SsHexinzhouislandInfo>(dataList -> {
                //将名字不重复id重复的数据删除掉
                //将当前集合中名字不重复id重复的数据删除掉
                for (SsHexinzhouislandInfo hexinzhouislandInfo : existing) {
                    String id = hexinzhouislandInfo.getId();
                    String name = hexinzhouislandInfo.getName();
                    for (int j = 0; j < dataList.size(); j++) {
                        if (Objects.equals(id, dataList.get(j).getId())
                                && !Objects.equals(name, dataList.get(j).getName())) {
                            delSsHexinzhouislandInfos.add(dataList.remove(j).getId());
                            j--;
                        }
                    }
                }
                for (SsHexinzhouislandInfo ssHexinzhouislandInfo: dataList) {
                    //将excel文件中的内容放入数据库中做条件查询得到一个集合，如果集合长度为空说明没查到，直接添加进数据库
                    //如果集合长度不为空说明添加的数据名字重复则失败
                    List<SsHexinzhouislandInfo> list = ssHexinzhouislandInfoMapper.list(ssHexinzhouislandInfo.getQuery(ssHexinzhouislandInfo));
                    if (list.size() == 0){
                        //如果集合为空说明与数据库中没有名字相同的一条数据，但是编号可能与库中数据相同导致主键冲突
                        int count = ssHexinzhouislandInfoMapper.insert(ssHexinzhouislandInfo);
                        successCount.addAndGet(count);
                    }else {
                        idList.add(ssHexinzhouislandInfo.getId());
                    }
                }
            })).sheet().doRead();
        } catch (IOException e) {
            throw new IllegalStateException("河心洲导入文件读取失败", e);
        }
        ids.put("failCount",idList.size());
        ids.put("failList",idList);
        ids.put("idRepeatList",delSsHexinzhouislandInfos);
        ids.put("idRepeatCount",delSsHexinzhouislandInfos.size());
        return ids;
    }
}
