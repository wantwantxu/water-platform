package com.bixww.auth.sys.convert;

import com.bixww.auth.sys.dto.SysSystemDto;
import com.bixww.auth.sys.model.SysSystem;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SysSystemConvert {

    SysSystemConvert INSTANCE = Mappers.getMapper(SysSystemConvert.class);

    SysSystemDto convert(SysSystem bean);

    SysSystem convert(SysSystemDto bean);

    List<SysSystemDto> convertDTO(List<SysSystem> list);

    List<SysSystem> convertVO(List<SysSystemDto> list);
}
