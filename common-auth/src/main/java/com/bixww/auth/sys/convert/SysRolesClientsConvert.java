package com.bixww.auth.sys.convert;

import com.bixww.auth.sys.dto.SysRolesClientsDto;
import com.bixww.auth.sys.model.SysRolesClients;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface SysRolesClientsConvert {

    SysRolesClientsConvert INSTANCE = Mappers.getMapper(SysRolesClientsConvert.class);

    SysRolesClientsDto convert(SysRolesClients bean);

    SysRolesClients convert(SysRolesClientsDto bean);

}
