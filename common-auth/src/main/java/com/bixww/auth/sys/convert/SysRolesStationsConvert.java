package com.bixww.auth.sys.convert;

import com.bixww.auth.sys.model.SysRolesStations;
import com.bixww.auth.sys.query.SysRolesStationsQuery;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface SysRolesStationsConvert {

    SysRolesStationsConvert INSTANCE = Mappers.getMapper(SysRolesStationsConvert.class);

    SysRolesStationsQuery convert(SysRolesStations bean);

    SysRolesStations convert(SysRolesStationsQuery bean);

}
