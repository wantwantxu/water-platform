package com.bixww.auth.sys.convert;


import com.bixww.auth.sys.dto.SysOfficeDto;
import com.bixww.auth.sys.model.SysOffice;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SysOfficeConvert {

    SysOfficeConvert INSTANCE = Mappers.getMapper(SysOfficeConvert.class);

    SysOfficeDto convert(SysOffice bean);

    SysOffice convert(SysOfficeDto bean);

    List<SysOfficeDto> convertDTO(List<SysOffice> list);

    List<SysOffice> convertVO(List<SysOfficeDto> list);

}
