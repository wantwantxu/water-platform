package com.bixww.sl.convert;

import com.bixww.sl.dto.StSoilRDto;
import com.bixww.sl.model.StSoilR;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface StSoilRConvert {

    StSoilRConvert INSTANCE = Mappers.getMapper(StSoilRConvert.class);

    StSoilRDto convert(StSoilR bean);

    StSoilR convert(StSoilRDto bean);

    List<StSoilRDto> convert(List<StSoilR> list);
}
