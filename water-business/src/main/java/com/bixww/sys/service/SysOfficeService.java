package com.bixww.sys.service;


import com.bixww.sys.dto.SysOfficeDto;
import com.bixww.sys.model.SysOffice;
import com.bixww.sys.query.SysOfficeQuery;

import java.util.ArrayList;
import java.util.List;

public interface SysOfficeService {
    int insertSysOffice(SysOfficeDto sysOfficeDto);

    /**
     * 条件查询
     */
    List<SysOffice> list(SysOfficeQuery query);


    /**
     * 批量删除
     */
    int delete(SysOfficeQuery query);

    /**
     * 修改
     */
    int update(SysOfficeDto sysOfficeDto);


  //  List<SysOfficeDto> selectOfficeByOfficeName(SysOfficeQuery query);
    /**
     * 导出
     *
     */
    List<SysOfficeDto> listOfficeData();

    /**
     *删除多项
     */
    int deleteMultiple(ArrayList<String> officeList);
}
