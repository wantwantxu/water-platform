package com.bixww.ss.convert;

import com.bixww.ss.dto.SsMessageTagDto;
import com.bixww.ss.model.SsMessageTag;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SsMessageTagConvert {
    SsMessageTagConvert INSTANCE = Mappers.getMapper(SsMessageTagConvert.class);

    SsMessageTagDto convert(SsMessageTag bean);

    SsMessageTag convert(SsMessageTagDto bean);

    List<SsMessageTagDto> convert(List<SsMessageTag> list);
}
