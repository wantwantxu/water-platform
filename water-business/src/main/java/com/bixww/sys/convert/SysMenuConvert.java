package com.bixww.sys.convert;

import com.bixww.sys.dto.SysMenuDto;
import com.bixww.sys.model.SysMenu;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;


@Mapper
public interface SysMenuConvert {

    SysMenuConvert INSTANCE = Mappers.getMapper(SysMenuConvert.class);

    SysMenuDto convert(SysMenu bean);

    SysMenu convert(SysMenuDto bean);

    List<SysMenuDto> convert(List<SysMenu> bean);
}
