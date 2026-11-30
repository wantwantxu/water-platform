package com.bixww.auth.sys.convert;

import com.bixww.auth.sys.dto.SysDictDto;
import com.bixww.auth.sys.model.SysDict;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SysDictConvert {

    SysDictConvert INSTANCE = Mappers.getMapper(SysDictConvert.class);

    SysDictDto convert(SysDict bean);

    SysDict convert(SysDictDto bean);

    List<SysDictDto> convertDto(List<SysDict> list);
}
