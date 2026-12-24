package com.bixww.hydrolink.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface HydroAuthDao {

    int countUserPermission(@Param("userId") String userId, @Param("permission") String permission);
}
