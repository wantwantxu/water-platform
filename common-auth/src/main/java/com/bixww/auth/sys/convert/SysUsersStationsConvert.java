package com.bixww.auth.sys.convert;

import com.bixww.auth.sys.model.SysUsersStations;
import com.bixww.auth.sys.query.SysUsersStationsQuery;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface SysUsersStationsConvert {

    SysUsersStationsConvert INSTANCE = Mappers.getMapper(SysUsersStationsConvert.class);

    SysUsersStationsQuery convert(SysUsersStations bean);

    SysUsersStations convert(SysUsersStationsQuery bean);

}
