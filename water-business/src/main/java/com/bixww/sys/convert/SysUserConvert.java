package com.bixww.sys.convert;

import com.bixww.sys.dto.SysUserDto;
import com.bixww.sys.model.SysUser;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SysUserConvert {

    SysUserConvert INSTANCE = Mappers.getMapper(SysUserConvert.class);

    SysUser convert(SysUserDto bean);

    SysUserDto convert(SysUser bean);

    List<SysUserDto> convertDto(List<SysUser> list);

    SysUser convertDto(SysUser selectUserByUsername);
}
