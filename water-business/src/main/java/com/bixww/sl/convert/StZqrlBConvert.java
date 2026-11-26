package com.bixww.sl.convert;

import com.bixww.sl.dto.StZqrlBDto;
import com.bixww.sl.model.StZqrlB;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface StZqrlBConvert {

    StZqrlBConvert INSTANCE = Mappers.getMapper(StZqrlBConvert.class);

    StZqrlBDto convert(StZqrlB bean);

    StZqrlB convert(StZqrlBDto bean);

    List<StZqrlBDto> convert(List<StZqrlB> list);
}
