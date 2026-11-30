package com.bixww.ss.convert;

import com.bixww.ss.dto.SsMessageDingDto;
import com.bixww.ss.model.SsMessageDing;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SsMessageDingConvert {

    SsMessageDingConvert INSTANCE = Mappers.getMapper(SsMessageDingConvert.class);

    SsMessageDingDto convert(SsMessageDing bean);

    SsMessageDing convert(SsMessageDingDto bean);

    List<SsMessageDingDto> convert(List<SsMessageDing> list);
}
