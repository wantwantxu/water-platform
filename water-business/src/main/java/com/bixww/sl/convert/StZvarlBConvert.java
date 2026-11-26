package com.bixww.sl.convert;

import com.bixww.sl.dto.StZvarlBDto;
import com.bixww.sl.model.StZvarlB;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface StZvarlBConvert {

    StZvarlBConvert INSTANCE = Mappers.getMapper(StZvarlBConvert.class);

    StZvarlBDto convert(StZvarlB bean);

    StZvarlB convert(StZvarlBDto bean);

    List<StZvarlBDto> convert(List<StZvarlB> list);
}
