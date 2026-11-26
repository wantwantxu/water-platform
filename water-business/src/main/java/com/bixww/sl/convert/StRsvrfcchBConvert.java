package com.bixww.sl.convert;

import com.bixww.sl.dto.StRsvrfcchBDto;
import com.bixww.sl.model.StRsvrfcchB;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface StRsvrfcchBConvert {

    StRsvrfcchBConvert INSTANCE = Mappers.getMapper(StRsvrfcchBConvert.class);

    StRsvrfcchBDto convert(StRsvrfcchB bean);

    StRsvrfcchB convert(StRsvrfcchBDto bean);



    List<StRsvrfcchBDto> convert(List<StRsvrfcchB> list);
}
