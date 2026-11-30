package com.bixww.ss.convert;

import com.bixww.ss.dto.SsHexinzhouislandInfoDto;
import com.bixww.ss.model.SsHexinzhouislandInfo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SsHexinzhouislandInfoConvert {

    SsHexinzhouislandInfoConvert INSTANCE = Mappers.getMapper(SsHexinzhouislandInfoConvert.class);

    SsHexinzhouislandInfoDto convert(SsHexinzhouislandInfo bean);

    SsHexinzhouislandInfo convert(SsHexinzhouislandInfoDto bean);

    List<SsHexinzhouislandInfoDto> convert(List<SsHexinzhouislandInfo> list);
}
