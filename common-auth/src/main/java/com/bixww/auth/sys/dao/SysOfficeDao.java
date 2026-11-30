package com.bixww.auth.sys.dao;

import com.bixww.auth.sys.dto.SysOfficeDto;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface SysOfficeDao {

    @Select("select * from ss_sys_office")
    List<SysOfficeDto> list();
}
