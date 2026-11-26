package com.bixww.sys.convert;

import com.bixww.sys.dto.SysSystemDto;
import com.bixww.sys.model.SysSystem;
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
