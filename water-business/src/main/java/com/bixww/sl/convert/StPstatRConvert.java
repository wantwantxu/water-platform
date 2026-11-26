package com.bixww.sl.convert;

import com.bixww.sl.dto.StPstatRDto;
import com.bixww.sl.model.StPstatR;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface StPstatRConvert {

    StPstatRConvert INSTANCE = Mappers.getMapper(StPstatRConvert.class);

    StPstatRDto convert(StPstatR bean);

    StPstatR convert(StPstatRDto bean);

    List<StPstatRDto> convert(List<StPstatR> list);
}
