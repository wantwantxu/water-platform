package com.bixww.sys.service;

import com.bixww.sys.dto.SysUsersStationsDto;
import com.bixww.sys.model.SysUsersStations;
import com.bixww.sys.query.SysUsersStationsQuery;

import java.util.ArrayList;
import java.util.List;

public interface SysUsersStationsService {

     List<SysUsersStationsDto> list(SysUsersStationsQuery query);

     List<SysUsersStations> listSelect(SysUsersStationsQuery query);

     int deleteById(SysUsersStationsQuery query);

     int insert(SysUsersStations query);

     int updateById(SysUsersStations query);

     int deleteMultiple(ArrayList<String> list);
}
