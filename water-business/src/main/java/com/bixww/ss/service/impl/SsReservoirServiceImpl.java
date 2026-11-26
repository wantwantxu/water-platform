package com.bixww.ss.service.impl;

import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.ss.convert.SsReservoirConvert;
import com.bixww.ss.dto.SsReservoirDto;
import com.bixww.ss.mapper.SsReservoirMapper;
import com.bixww.ss.model.SsReservoir;
import com.bixww.ss.query.SsReservoirQuery;
import com.bixww.ss.service.SsReservoirService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class SsReservoirServiceImpl implements SsReservoirService {

    @Resource
    private SsReservoirMapper mapper;

    @Override
    public int delete(SsReservoirQuery query) {
        return mapper.deleteById(query.getStcd());
    }

    @Override
    public int deleteMultiple(ArrayList<String> stcdList) {
        return mapper.deleteMultiple(stcdList);
    }

    @Override
    public int update(SsReservoirDto ssReservoirDto) {
        return mapper.updateById(SsReservoirConvert.INSTANCE.convert(ssReservoirDto));
    }

    @Override
    public List<SsReservoirDto> getOne(SsReservoirQuery query) {
        LambdaQueryWrapper<SsReservoir> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.isNotBlank(query.getStnm()), SsReservoir::getStnm, query.getStnm());
        List<SsReservoir> list = mapper.selectList(queryWrapper);
        if(list == null || list.isEmpty()){
            return Collections.emptyList();
        }
        return SsReservoirConvert.INSTANCE.convert(list);
    }

    @Override
    public void exportData(HttpServletResponse response, SsReservoirQuery query) {
        //设置下载信息
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
        String fileName = "水位扩展信息";
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        //查询数据库
        List<SsReservoirDto> list = getOne(query);
        //调用方法进行写操作
        try {
            EasyExcelFactory.write(response.getOutputStream(), SsReservoirDto.class).sheet("水位扩展信息").doWrite(list);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
