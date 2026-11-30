package com.bixww.auth.sys.service.impl;


import com.bixww.auth.sys.convert.SysOfficeConvert;
import com.bixww.auth.sys.dto.SysOfficeDto;
import com.bixww.auth.sys.mapper.SysOfficeMapper;
import com.bixww.auth.sys.model.SysOffice;
import com.bixww.auth.sys.query.SysOfficeQuery;
import com.bixww.auth.sys.service.SysOfficeService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SysOfficeServiceImpl implements SysOfficeService {
    @Autowired
    private SysOfficeMapper sysOfficeMapper;

    @Override
    public int insertSysOffice(SysOfficeDto sysOfficeDto) {
        return sysOfficeMapper.insert(SysOfficeConvert.INSTANCE.convert(sysOfficeDto));

    }

    @Override
    public List<SysOffice> list(SysOfficeQuery query) {
        return sysOfficeMapper.list(query);
    }

    @Override
    public int delete(SysOfficeQuery query) {
        return sysOfficeMapper.deleteById(query.getId());
    }

    /**
     *删除多项
     */
    @Override
    public int deleteMultiple(ArrayList<String> officeList) {
        int result = sysOfficeMapper.deleteMultiple(officeList);
        return result;
    }

    @Override
    public int update(SysOfficeDto sysOfficeDto) {
        return sysOfficeMapper.updateById(SysOfficeConvert.INSTANCE.convert(sysOfficeDto));
    }

/*    @Override
    public List<SysOfficeDto> selectOfficeByOfficeName(SysOfficeQuery query) {
        return SysOfficeConvert.INSTANCE.convertDTO(sysOfficeMapper.selectOfficeByOfficeName(query));

    }*/

    @Override
    public List<SysOfficeDto> listOfficeData() {
        List<SysOfficeDto> offices = sysOfficeMapper.selectAll();
        System.out.println(offices);
        //创建ExcelOfficeDTO列表 将office转换为ExcelOfficeDTO列表
        ArrayList<SysOfficeDto> list = new ArrayList<>();
        offices.forEach(office->{
            SysOfficeDto excelDictDTO = new SysOfficeDto();
            BeanUtils.copyProperties(office,excelDictDTO);
            list.add(excelDictDTO);
        });
        System.out.println(list);
        return list;
    }

}
