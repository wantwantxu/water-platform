package com.bixww.sys.convert;


import com.bixww.sys.dto.SysOfficeDto;
import com.bixww.sys.model.SysOffice;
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
