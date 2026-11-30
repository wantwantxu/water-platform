package com.bixww.ss.convert;

import com.bixww.ss.dto.SsMessagePersonDto;
import com.bixww.ss.model.SsMessagePerson;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SsMessagePersonConvert {

    SsMessagePersonConvert INSTANCE = Mappers.getMapper(SsMessagePersonConvert.class);

    SsMessagePersonDto convert(SsMessagePerson bean);

    SsMessagePerson convert(SsMessagePersonDto bean);

    List<SsMessagePersonDto> convert(List<SsMessagePerson> list);
}
