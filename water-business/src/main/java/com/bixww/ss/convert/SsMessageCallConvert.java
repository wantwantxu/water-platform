package com.bixww.ss.convert;

import com.bixww.ss.dto.SsMessageCallDto;
import com.bixww.ss.model.SsMessageCall;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SsMessageCallConvert {

    SsMessageCallConvert INSTANCE = Mappers.getMapper(SsMessageCallConvert.class);

    SsMessageCallDto convert(SsMessageCall bean);

    SsMessageCall convert(SsMessageCallDto bean);

    List<SsMessageCallDto> convert(List<SsMessageCall> list);
}
