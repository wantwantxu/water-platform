package com.bixww.ss.dao;

import com.bixww.ss.dto.SsHexinzhouislandInfoDto;
import com.bixww.ss.model.SsHexinzhouislandInfo;
import com.bixww.sl.query.StQuery;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
@Mapper
public interface SsHexinzhouislandInfoDao {


    List<SsHexinzhouislandInfoDto> list(@Param("queryParam")StQuery query);

    @Insert("INSERT INTO ss_hexinzhouisland_info " +
            "(id,name,address,lgtd,lttd,area,population,prepare_transfer,immediately_transfer,contact_user,contact_number) " +
            "VALUES (#{id},#{name},#{address},#{lgtd},#{lttd},#{area},#{population},#{prepareTransfer},#{immediatelyTransfer},#{contactUser},#{contactNumber})")
    int insert(SsHexinzhouislandInfo ssHexinzhouislandInfo);

    @Select("select count(id) from ss_hexinzhouisland_info")
    int findAllCount();
}
