package com.bixww.ss.convert;

import com.bixww.ss.dto.SsMessageConfigDto;
import com.bixww.ss.model.SsMessageConfig;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SsMessageConfigConvert {

    SsMessageConfigConvert INSTANCE = Mappers.getMapper(SsMessageConfigConvert.class);

    SsMessageConfigDto convert(SsMessageConfig bean);

    SsMessageConfig convert(SsMessageConfigDto bean);

    List<SsMessageConfigDto> convert(List<SsMessageConfig> list);
}
