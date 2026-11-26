package com.bixww.sys.convert;

import com.bixww.sys.dto.SysLogDto;
import com.bixww.sys.model.SysLog;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SysLogConvert {

    SysLogConvert INSTANCE = Mappers.getMapper(SysLogConvert.class);

    SysLog convert(SysLogDto bean);

    SysLogDto convert(SysLog bean);

    List<SysLogDto> convertDTO(List<SysLog> list);
}
