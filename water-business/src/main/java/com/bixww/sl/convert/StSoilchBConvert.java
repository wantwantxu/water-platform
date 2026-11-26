package com.bixww.sl.convert;
import com.bixww.sl.dto.StSoilchBDto;
import com.bixww.sl.model.StSoilchB;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface StSoilchBConvert {


    StSoilchBConvert INSTANCE = Mappers.getMapper(StSoilchBConvert.class);

    StSoilchBDto convert(StSoilchB bean);

    StSoilchB convert(StSoilchBDto bean);

    List<StSoilchBDto> convert(List<StSoilchB> list);
}
