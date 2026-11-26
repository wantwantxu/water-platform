package com.bixww.sl.convert;

import com.bixww.sl.dto.StRsvrfsrBDto;
import com.bixww.sl.model.StRsvrfsrB;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface StRsvrfsrBConvert {

    StRsvrfsrBConvert INSTANCE = Mappers.getMapper(StRsvrfsrBConvert.class);

    StRsvrfsrBDto convert(StRsvrfsrB bean);

    StRsvrfsrB convert(StRsvrfsrBDto bean);



    List<StRsvrfsrBDto> convert(List<StRsvrfsrB> list);
}
