package com.bixww.ss.convert;

import com.bixww.ss.dto.SsWarnConfigDto;
import com.bixww.ss.model.SsWarnConfig;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SsWarnConfigConvert {

    SsWarnConfigConvert INSTANCE = Mappers.getMapper(SsWarnConfigConvert.class);

    SsWarnConfigDto convert(SsWarnConfig bean);

    SsWarnConfig convert(SsWarnConfigDto bean);

    List<SsWarnConfigDto> convert(List<SsWarnConfig> list);
}
