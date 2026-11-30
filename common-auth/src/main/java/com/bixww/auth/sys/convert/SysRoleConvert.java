package com.bixww.auth.sys.convert;

import com.bixww.auth.sys.dto.SysRoleDto;
import com.bixww.auth.sys.model.SysRole;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SysRoleConvert {

    SysRoleConvert INSTANCE = Mappers.getMapper(SysRoleConvert.class);

    SysRoleDto convert(SysRole bean);

    SysRole convert(SysRoleDto bean);

    List<SysRoleDto> convertDTO(List<SysRole> list);

    List<SysRole> convertVO(List<SysRoleDto> list);

}
