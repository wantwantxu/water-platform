package com.bixww.forecast.giuh.dao;


import org.apache.ibatis.annotations.Param;

public interface GridsetTmDao {

    String getNewTm(@Param("status") String status);
}
