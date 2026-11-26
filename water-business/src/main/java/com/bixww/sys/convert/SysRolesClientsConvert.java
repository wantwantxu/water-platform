package com.bixww.sys.convert;

import com.bixww.sys.dto.SysRolesClientsDto;
import com.bixww.sys.model.SysRolesClients;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface SysRolesClientsConvert {

    SysRolesClientsConvert INSTANCE = Mappers.getMapper(SysRolesClientsConvert.class);

    SysRolesClientsDto convert(SysRolesClients bean);

    SysRolesClients convert(SysRolesClientsDto bean);

}
