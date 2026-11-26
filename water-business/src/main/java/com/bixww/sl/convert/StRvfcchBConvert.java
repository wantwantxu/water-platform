package com.bixww.sl.convert;

import com.bixww.sl.dto.StRvfcchBDto;
import com.bixww.sl.model.StRvfcchB;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface StRvfcchBConvert {

    StRvfcchBConvert INSTANCE = Mappers.getMapper(StRvfcchBConvert.class);

    StRvfcchBDto convert(StRvfcchB bean);

    StRvfcchB convert(StRvfcchBDto bean);

    List<StRvfcchBDto> convert(List<StRvfcchB> list);
}
