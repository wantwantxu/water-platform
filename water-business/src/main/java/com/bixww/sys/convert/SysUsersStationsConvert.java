package com.bixww.sys.convert;

import com.bixww.sys.model.SysUsersStations;
import com.bixww.sys.query.SysUsersStationsQuery;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface SysUsersStationsConvert {

    SysUsersStationsConvert INSTANCE = Mappers.getMapper(SysUsersStationsConvert.class);

    SysUsersStationsQuery convert(SysUsersStations bean);

    SysUsersStations convert(SysUsersStationsQuery bean);

}
