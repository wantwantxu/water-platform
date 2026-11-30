package com.bixww.auth.sys.convert;

import com.bixww.auth.sys.dto.SysLogDto;
import com.bixww.auth.sys.model.SysLog;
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
